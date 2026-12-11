package com.heldertheking.deathdiary;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;

public class DeathDiaryFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        DeathDiaryClientHandler.registerBindings(
                _ -> { },
                KeyMappingHelper::registerKeyMapping
        );

        DeathDiaryClientHandler.onAddReloadListeners(
                ResourceLoader.get(PackType.CLIENT_RESOURCES)::registerReloadListener
        );

        ClientPlayConnectionEvents.JOIN.register((_, _, _) ->
                DeathDiaryClientHandler.onLogin());
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) ->
                DeathDiaryClientHandler.onLogout());

        ClientTickEvents.END_CLIENT_TICK.register(_ ->
                DeathDiaryClientHandler.onClientTick());

        ScreenEvents.AFTER_INIT.register((_, screen, _, _) -> {
            DeathDiaryClientHandler.onScreenOpen(screen);
            DeathDiaryClientHandler.onScreenInit(screen, Screens.getWidgets(screen)::add);
        });
    }
}
