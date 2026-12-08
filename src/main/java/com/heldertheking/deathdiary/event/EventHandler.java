package com.heldertheking.deathdiary.event;

import com.heldertheking.deathdiary.DeathDiary;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.InventoryRecorder;
import com.heldertheking.deathdiary.recorder.DeathRecorder;
import com.heldertheking.deathdiary.screen.DeathSprites;
import com.heldertheking.deathdiary.screen.DiaryListScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = DeathDiary.MODID, value = Dist.CLIENT)
public class EventHandler {

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        DiarySession.open();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        DiarySession.close();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        InventoryRecorder.tick();
    }

    @SubscribeEvent
    public static void onScreen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof DeathScreen screen) {
            DeathRecorder.record(screen);
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof StatsScreen screen)) return;

        SpriteIconButton button = SpriteIconButton.builder(
                        Component.literal("Death Diary"),
                        b -> Minecraft.getInstance().setScreenAndShow(new DiaryListScreen(screen)),
                        true) // icon only
                .size(20, 20)
                .sprite(Identifier.fromNamespaceAndPath("deathdiary", "diary"), 16, 16)
                .build();

        button.setPosition(screen.width / 2 + 104, screen.height - 26);
        button.setTooltip(Tooltip.create(Component.literal("Death Diary")));
        event.addListener(button);
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(
                Identifier.fromNamespaceAndPath("deathdiary", "death_sprites"),
                DeathSprites.INSTANCE
        );
    }
}
