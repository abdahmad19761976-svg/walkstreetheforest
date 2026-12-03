package com.walkstreetheforest.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent TREE_WALK = register("tree_walk");
    public static final SoundEvent TREE_RARE = register("tree_rare");
    public static final SoundEvent TREE_HURT = register("tree_hurt");

    private static SoundEvent register(String name) {
        Identifier id = new Identifier("walkstreetheforest", name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void registerSounds() {
    }
}
