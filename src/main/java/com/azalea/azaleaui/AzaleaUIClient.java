package com.azalea.azaleaui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class AzaleaUIClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 注册渲染回调
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            com.azalea.azaleaui.IslandHud.INSTANCE.render(context, tickDelta);
        });
    }
}