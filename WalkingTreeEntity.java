package com.walkstreetheforest.entity;

import com.walkstreetheforest.sound.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WalkingTreeEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> ROOTED = DataTracker.registerData(WalkingTreeEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int waitTimer = 0;
    private int fleeTimer = 0;

    public WalkingTreeEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setRooted(true);
        this.waitTimer = 1200 + this.random.nextInt(2400);
    }

    public static DefaultAttributeContainer.Builder createTreeAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 80.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.55)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ROOTED, true);
    }

    public boolean isRooted() {
        return this.dataTracker.get(ROOTED);
    }

    public void setRooted(boolean rooted) {
        this.dataTracker.set(ROOTED, rooted);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0) {
            @Override
            public boolean canStart() {
                return !isRooted() && super.canStart();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        // 12% Rare Ambient Sound
        if (this.age % 200 == 0 && this.random.nextFloat() < 0.12f) {
            this.getWorld().playSound(null, this.getBlockPos(), ModSounds.TREE_RARE, SoundCategory.HOSTILE, 1.2f, 0.9f);
        }

        PlayerEntity watchingPlayer = getWatchingPlayer();

        if (!isRooted()) {
            if (this.age % 40 == 0) {
                this.getWorld().playSound(null, this.getBlockPos(), ModSounds.TREE_WALK, SoundCategory.HOSTILE, 1.0f, 1.0f);
            }

            // If player looks at the walking tree, sprint far away then stop and root
            if (watchingPlayer != null && fleeTimer <= 0) {
                Vec3d awayDir = this.getPos().subtract(watchingPlayer.getPos()).normalize().multiply(28.0);
                this.getNavigation().startMovingTo(this.getX() + awayDir.x, this.getY(), this.getZ() + awayDir.z, 1.35);
                this.fleeTimer = 80;
            }

            if (fleeTimer > 0) {
                fleeTimer--;
                if (fleeTimer == 0) {
                    this.getNavigation().stop();
                    this.setRooted(true);
                    this.waitTimer = 2400 + this.random.nextInt(3600);
                }
            }
        } else {
            this.getNavigation().stop();
            if (waitTimer > 0) {
                waitTimer--;
            } else {
                // 4% rare chance to walk at night
                boolean isNight = this.getWorld().isNight();
                float walkChance = isNight ? 0.04f : 0.01f;

                if (this.age % 100 == 0 && this.random.nextFloat() < walkChance && watchingPlayer == null) {
                    this.setRooted(false);
                    this.fleeTimer = 160;
                }
            }
        }
    }

    private PlayerEntity getWatchingPlayer() {
        for (PlayerEntity player : this.getWorld().getPlayers()) {
            if (player.squaredDistanceTo(this) < 1024.0) {
                Vec3d lookVec = player.getRotationVec(1.0F).normalize();
                Vec3d toTree = new Vec3d(this.getX() - player.getX(), this.getEyeY() - player.getEyeY(), this.getZ() - player.getZ()).normalize();
                if (lookVec.dotProduct(toTree) > 0.94) {
                    return player;
                }
            }
        }
        return null;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        this.getWorld().playSound(null, this.getBlockPos(), ModSounds.TREE_HURT, SoundCategory.HOSTILE, 1.5f, 1.0f);

        // 12% rare chance to drop wood without dying
        if (!this.getWorld().isClient && this.random.nextFloat() < 0.12f) {
            this.dropStack(new ItemStack(Items.OAK_LOG, 1 + this.random.nextInt(3)));
            this.getWorld().playSound(null, this.getBlockPos(), ModSounds.TREE_RARE, SoundCategory.HOSTILE, 1.0f, 1.1f);
        }

        if (source.getAttacker() instanceof PlayerEntity player) {
            this.setRooted(false);
            this.setTarget(player);
        }

        return super.damage(source, amount);
    }
}
