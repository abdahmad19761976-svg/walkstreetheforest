package com.walkstreetheforest;

import com.walkstreetheforest.entity.WalkingTreeEntity;
import com.walkstreetheforest.sound.ModSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;

public class WalksTreeTheForestMod implements ModInitializer {
    public static final String MOD_ID = "walkstreetheforest";

    public static final EntityType<WalkingTreeEntity> WALKING_TREE = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(MOD_ID, "walking_tree"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, WalkingTreeEntity::new)
                    .dimensions(EntityDimensions.fixed(1.4f, 4.5f))
                    .build()
    );

    @Override
    public void onInitialize() {
        ModSounds.registerSounds();
        FabricDefaultAttributeRegistry.register(WALKING_TREE, WalkingTreeEntity.createTreeAttributes());

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_BEACH)),
                SpawnGroup.MONSTER,
                WALKING_TREE,
                4,
                1,
                1
        );

        SpawnRestriction.register(
                WALKING_TREE,
                SpawnRestriction.Location.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                (type, world, spawnReason, pos, random) -> true
        );
    }
}
