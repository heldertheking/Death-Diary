package com.heldertheking.deathdiary;

import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.gui.screen.DiaryDetailsViewScreen;
import com.heldertheking.deathdiary.gui.screen.DiaryGridViewScreen;
import com.heldertheking.deathdiary.gui.sprite.TombstoneSpriteManager;
import com.heldertheking.deathdiary.recorder.DeathRecorder;
import com.heldertheking.deathdiary.recorder.InventoryRecorder;
import com.heldertheking.deathdiary.recorder.PlayerRecorder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class DeathDiaryClientHandler {
    public static void onLogin() {
        DiarySession.open();
    }

    public static void onLogout() {
        DiarySession.close();
    }

    public static void onClientTick() {
        InventoryRecorder.tick();
        PlayerRecorder.tick();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        while (DeathDiaryKeyMappings.OPEN_LAST_DEATH_DETAILS_MAPPING.consumeClick()) {
            var store = DiarySession.getStore();
            if (store == null) continue;

            var entry = store.latest();
            if (entry.isEmpty()) {
                mc.player.sendOverlayMessage(
                        Component.translatable("message.deathdiary.no_last_death")
                                .withStyle(ChatFormatting.RED)
                );
                return;
            }

            mc.setScreenAndShow(new DiaryDetailsViewScreen(null, entry.get()));
        }

        while (DeathDiaryKeyMappings.OPEN_LIST_MAPPING.consumeClick()) {
            mc.setScreenAndShow(new DiaryGridViewScreen(null));
        }
    }

    public static void onScreenOpen(Screen screen) {
        if (screen instanceof DeathScreen deathScreen) {
            DeathRecorder.record(deathScreen);
        }
    }

    public static void onScreenInit(Screen rawScreen, Consumer<AbstractWidget> addWidget) {
        if (!(rawScreen instanceof StatsScreen screen)) return;

        SpriteIconButton button = SpriteIconButton.builder(
                        Component.translatable("tooltip.deathdiary.statistics.icon"),
                        _ -> Minecraft.getInstance().setScreenAndShow(new DiaryGridViewScreen(screen)),
                        true) // icon only
                .size(20, 20)
                .sprite(Identifier.fromNamespaceAndPath("deathdiary", "diary"), 16, 16)
                .build();

        button.setPosition(screen.width / 2 + 104, screen.height - 26);
        button.setTooltip(Tooltip.create(Component.translatable("tooltip.deathdiary.statistics.icon")));

        addWidget.accept(button);
    }

    public static void onAddReloadListeners(BiConsumer<Identifier, PreparableReloadListener> register) {
        register.accept(TombstoneSpriteManager.ID, TombstoneSpriteManager.INSTANCE);
    }

    public static void registerBindings(Consumer<KeyMapping.Category> registerCategory, Consumer<KeyMapping> register) {
        registerCategory.accept(DeathDiaryKeyMappings.DEATH_DIARY_CATEGORY);
        register.accept(DeathDiaryKeyMappings.OPEN_LIST_MAPPING);
        register.accept(DeathDiaryKeyMappings.OPEN_LAST_DEATH_DETAILS_MAPPING);
    }
}
