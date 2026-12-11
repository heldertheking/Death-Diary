package com.heldertheking.deathdiary;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber
public class DeathDiary {
    // =======================
    //     Event Listeners
    // =======================

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        DeathDiaryClientHandler.registerBindings(event::registerCategory, event::register);
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddClientReloadListenersEvent event) {
        DeathDiaryClientHandler.onAddReloadListeners(event::addListener);
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        DeathDiaryClientHandler.onLogin();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        DeathDiaryClientHandler.onLogout();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        DeathDiaryClientHandler.onClientTick();
    }

    /// Detect player death.
    @SubscribeEvent
    public static void onScreen(ScreenEvent.Opening event) {
        DeathDiaryClientHandler.onScreenOpen(event.getNewScreen());
    }

    /// Inject custom Icon onto statistics screen.
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        DeathDiaryClientHandler.onScreenInit(event.getScreen(), event::addListener);
    }


}
