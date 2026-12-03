package com.walkstreetheforest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class WalksTreeTheForestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(WalksTreeTheForestMod.WALKING_TREE, EmptyEntityRenderer::new);
    }
}
