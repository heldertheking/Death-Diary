package com.heldertheking.deathdiary.event;

import com.heldertheking.deathdiary.DeathDiary;
import com.heldertheking.deathdiary.DeathDiaryKeyMappings;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.heldertheking.deathdiary.diary.JsonDiaryStore;
import com.heldertheking.deathdiary.recorder.InventoryRecorder;
import com.heldertheking.deathdiary.recorder.DeathRecorder;
import com.heldertheking.deathdiary.recorder.PlayerRecorder;
import com.heldertheking.deathdiary.screen.DiaryDetailsScreen;
import com.heldertheking.deathdiary.screen.sprite.TombstoneSprites;
import com.heldertheking.deathdiary.screen.DiaryListScreen;
import net.minecraft.ChatFormatting;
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
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid = DeathDiary.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    private final DiaryStore store = DiarySession.getStore();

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
        PlayerRecorder.tick();
    }

    /// Detect player death.
    @SubscribeEvent
    public static void onScreen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof DeathScreen screen) {
            DeathRecorder.record(screen);
        }
    }

    /// Inject custom Icon onto statistics screen.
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

    /// Event listener for reloading textures or /reload command.
    @SubscribeEvent
    public static void onAddReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(
                Identifier.fromNamespaceAndPath("deathdiary", "death_sprites"),
                TombstoneSprites.INSTANCE
        );
    }

    /// Register key mappings and category
    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.registerCategory(DeathDiaryKeyMappings.DEATH_DIARY_CATEGORY);
        event.register(DeathDiaryKeyMappings.OPEN_LIST_MAPPING);
        event.register(DeathDiaryKeyMappings.OPEN_LAST_DEATH_DETAILS_MAPPING);
    }

    /// Listen on mapped keys and open screens
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        while (DeathDiaryKeyMappings.OPEN_LAST_DEATH_DETAILS_MAPPING.consumeClick()) {
            var entry = DiarySession.getStore().lastDeath();

            if (entry == null) {
                mc.player.sendOverlayMessage(
                        Component.translatable("message.deathdiary.no_last_death")
                                .withStyle(ChatFormatting.RED)
                );
                return;
            }

            mc.setScreenAndShow(new DiaryDetailsScreen(null, entry));
        }

        while (DeathDiaryKeyMappings.OPEN_LIST_MAPPING.consumeClick()) {
            mc.setScreenAndShow(new DiaryListScreen(null));
        }
    }
}
