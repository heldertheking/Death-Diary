package com.heldertheking.deathdiary.gui.screen;

import com.heldertheking.deathdiary.Constants;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.StackCodec;
import com.heldertheking.deathdiary.gui.entity.DummyPlayer;
import com.heldertheking.deathdiary.gui.entity.DummyPlayerFactory;
import com.heldertheking.deathdiary.gui.widget.InventorySnapshotWidget;
import com.heldertheking.deathdiary.gui.widget.LinkedText;
import com.heldertheking.deathdiary.gui.widget.PlayerSnapshotWidget;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class DiaryDetailsViewScreen extends Screen {
    private static final int SCREEN_HEADER_HEIGHT = 33;
    private static final int SCREEN_FOOTER_HEIGHT = 33;

    private static final int PLAYER_SNAPSHOT_HEIGHT = 102;
    private static final int PLAYER_SNAPSHOT_WIDTH = PLAYER_SNAPSHOT_HEIGHT * 7 / 10; // Keeps 7/10 Aspect-ration like in inventory
    private static final int PLAYER_SNAPSHOT_SCALE = Math.round(PLAYER_SNAPSHOT_HEIGHT * 0.43F);
    private static final int WIDGET_GAP = 12;

    // Textures & Widgets
    private static final Identifier TEXTURE_LIST_BACKGROUND = Identifier
            .withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    // Variables
    private final Screen parent;
    private final DiaryEntry entry;
    private DummyPlayer dummy;

    public DiaryDetailsViewScreen(Screen parent, DiaryEntry entry) {
        super(Component.translatable("screen.detail_view.title"));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        // Setup dummy
        dummy = DummyPlayerFactory.create(entry.player()).orElse(null);

        // Heading
        StringWidget titleWidget = new StringWidget(title, font);
        titleWidget.setPosition(centerX(titleWidget.getWidth()), 12);
        addRenderableWidget(titleWidget);

        // Death message
        StringWidget message = new StringWidget(parseDeathMessage(), font);
        message.setPosition(centerX(message.getWidth()), SCREEN_HEADER_HEIGHT + 8);
        addRenderableWidget(message);

        // Gray Info line
        buildInfoLine(message.getY() + font.lineHeight + 4);

        // Center PlayerPreviewWidget + DeathInventoryWidget together in the remaining viewport space
        int contentTop = SCREEN_HEADER_HEIGHT + 24;
        int contentBottom = height - SCREEN_FOOTER_HEIGHT;
        int contentY = contentTop + Math.max(0, (contentBottom - contentTop - InventorySnapshotWidget.INVENTORY_HEIGHT) / 2);

        boolean hasDummy = dummy != null;
        int groupStartX = centerX(
                InventorySnapshotWidget.INVENTORY_WIDTH + (hasDummy ? PLAYER_SNAPSHOT_WIDTH + WIDGET_GAP : 0)
        );

        if (hasDummy) {
            addRenderableWidget(new PlayerSnapshotWidget(
                    groupStartX,
                    contentY,
                    PLAYER_SNAPSHOT_WIDTH,
                    PLAYER_SNAPSHOT_HEIGHT,
                    PLAYER_SNAPSHOT_SCALE,
                    0.0625F,
                    () -> dummy
            ));
        }

        int inventoryX = hasDummy ? groupStartX + PLAYER_SNAPSHOT_WIDTH + WIDGET_GAP : groupStartX;
        addRenderableWidget(new InventorySnapshotWidget(inventoryX, contentY, extractInventoryMap(entry.inventory())));

        // Done button
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(centerX(200), height - 26, 200, 20)
                .build());
    }

    /**
     * Maps the stored snapshot to the slot-index map expected by {@link InventorySnapshotWidget}.
     */
    private static Map<Integer, ItemStack> extractInventoryMap(DiaryEntry.InventorySnapshot snapshot) {
        if (snapshot == null || snapshot.slots().isEmpty() || Minecraft.getInstance().level == null) {
            return Map.of();
        }

        HolderLookup.Provider registries = Minecraft.getInstance().level.registryAccess();
        Map<Integer, ItemStack> map = new HashMap<>(snapshot.slots().size());
        for (DiaryEntry.InventorySnapshot.Slot slot : snapshot.slots()) {
            ItemStack stack = StackCodec.decode(slot.item(), registries);
            if (!stack.isEmpty()) {
                map.put(slot.slot(), stack);
            }
        }
        return map;
    }

    @Override
    public void onClose() {
        // Plain setScreen (like vanilla) instead of setScreenAndShow, which forces an extra frame render mid-input
        minecraft.gui.setScreen(parent);
        if (parent != null) {
            parent.setFocused(null);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int bottom = height - SCREEN_FOOTER_HEIGHT;

        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_LIST_BACKGROUND,
                0, SCREEN_HEADER_HEIGHT, 0, 0, width, bottom - SCREEN_HEADER_HEIGHT, 32, 32);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, SCREEN_HEADER_HEIGHT - 2, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, bottom, 0, 0, width, 2, 32, 2);
    }

    private void buildInfoLine(int infoY) {
        var location = entry.location();
        String coords = "%s %s %s".formatted(location.x(), location.y(), location.z());
        String command = "/execute in %s run tp @s %s".formatted(location.dimension(), coords);

        Component before = Component.literal(Constants.TIME_FORMATTER.format(entry.timestamp()) + "  •  ").withStyle(ChatFormatting.GRAY);
        Component link = Component.literal(coords);
        Component after = Component.literal("  •  " + dimensionName(location.dimension())).withStyle(ChatFormatting.GRAY);

        int x = centerX((font.width(before) + font.width(link) + font.width(after)));

        StringWidget beforeWidget = new StringWidget(before, font);
        beforeWidget.setPosition(x, infoY);
        addRenderableWidget(beforeWidget);

        LinkedText linkWidget = new LinkedText(x + font.width(before), infoY, font, link,
                () -> minecraft.setScreenAndShow(new ChatScreen(command, false)));
        linkWidget.setTooltip(Tooltip.create(Component.literal(command)));
        addRenderableWidget(linkWidget);

        StringWidget afterWidget = new StringWidget(after, font);
        afterWidget.setPosition(x + font.width(before) + font.width(link), infoY);
        addRenderableWidget(afterWidget);
    }

    private Component parseDeathMessage() {
        if (minecraft.player == null) return Component.translatable("message.deathdiary.death.unknown");

        return ComponentSerialization.CODEC
                .parse(minecraft.player.registryAccess()
                        .createSerializationContext(JsonOps.INSTANCE), entry.message())
                .result()
                .orElse(Component.translatable("message.deathdiary.death.unknown"));
    }

    private static String dimensionName(String id) {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) return id;

        StringBuilder name = new StringBuilder();
        for (String word : parsed.getPath().split("_")) {
            if (word.isEmpty()) continue;
            if (!name.isEmpty()) name.append(' ');
            name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }

        // vanilla dimensions show just the name, modded ones get their mod ID in front
        return parsed.getNamespace().equals("minecraft") ? name.toString() : parsed.getNamespace() + ": " + name;
    }

    private int centerX(int componentWidth) {
        return (width - componentWidth) / 2;
    }
}
