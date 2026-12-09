package com.heldertheking.deathdiary.screen;

import com.google.gson.JsonElement;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.player.DiaryDummyPlayer;
import com.heldertheking.deathdiary.player.DummyPlayerFactory;
import com.heldertheking.deathdiary.screen.widget.DeathInventoryWidget;
import com.heldertheking.deathdiary.screen.widget.LinkText;
import com.heldertheking.deathdiary.screen.widget.PlayerPreviewWidget;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class DiaryDetailsScreen extends Screen {
    private static final int VIEW_TOP = 33;
    private static final int FOOTER_HEIGHT = 33;
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd MMM HH:mm").withZone(ZoneId.systemDefault());
    private static final Identifier LIST_BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    private static final int PLAYER_PREVIEW_HEIGHT = 102; // Matches DeathInventoryWidget.HEIGHT
    private static final int PLAYER_PREVIEW_WIDTH = PLAYER_PREVIEW_HEIGHT * 7 / 10;
    private static final int PLAYER_PREVIEW_SCALE = Math.round(PLAYER_PREVIEW_HEIGHT * 0.43F);
    private static final int WIDGET_GAP = 12;

    private final Screen parent;
    private final DiaryEntry entry;

    private DiaryDummyPlayer dummy;

    public DiaryDetailsScreen(Screen parent, DiaryEntry entry) {
        super(Component.literal("Death Diary Details"));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        // Setup dummy
        dummy = DummyPlayerFactory
                .create(entry.player())
                .orElse(null);

        // Setup Heading
        StringWidget heading = new StringWidget(title, font);
        heading.setPosition((width - heading.getWidth()) / 2, 12);
        addRenderableWidget(heading);

        // Death message
        StringWidget message = new StringWidget(parseDeathMessage(), font);
        message.setPosition((width - message.getWidth()) / 2, VIEW_TOP + 8);
        addRenderableWidget(message);

        // Gray info line: time, coordinates, dimension
        var loc = entry.location();
        String coords = loc.x() + " " + loc.y() + " " + loc.z();
        String command = "/execute in " + loc.dimension() + " run tp @s " + coords;
        int infoY = message.getY() + font.lineHeight + 4;

        Component before = Component.literal(TIME.format(entry.timestamp()) + "  •  ").withStyle(ChatFormatting.GRAY);
        Component link = Component.literal(coords);
        Component after = Component.literal("  •  " + dimensionName(loc.dimension())).withStyle(ChatFormatting.GRAY);

        int x = (width - (font.width(before) + font.width(link) + font.width(after))) / 2;

        StringWidget beforeWidget = new StringWidget(before, font);
        beforeWidget.setPosition(x, infoY);
        addRenderableWidget(beforeWidget);

        LinkText linkWidget = new LinkText(x + font.width(before), infoY, font, link,
                () -> minecraft.setScreenAndShow(new ChatScreen(command, false)));
        linkWidget.setTooltip(Tooltip.create(Component.literal(command)));
        addRenderableWidget(linkWidget);

        StringWidget afterWidget = new StringWidget(after, font);
        afterWidget.setPosition(x + font.width(before) + font.width(link), infoY);
        addRenderableWidget(afterWidget);

        // Center PlayerPreviewWidget + DeathInventoryWidget together in the remaining viewport space
        int contentTop = VIEW_TOP + 24;
        int contentBottom = height - FOOTER_HEIGHT;
        int contentY = contentTop + Math.max(0, (contentBottom - contentTop - DeathInventoryWidget.HEIGHT) / 2);

        boolean hasDummy = dummy != null;
        int totalGroupWidth = DeathInventoryWidget.WIDTH + (hasDummy ? PLAYER_PREVIEW_WIDTH + WIDGET_GAP : 0);
        int groupStartX = (width - totalGroupWidth) / 2;

        if (hasDummy) {
            addRenderableWidget(new PlayerPreviewWidget(
                    groupStartX,
                    contentY,
                    PLAYER_PREVIEW_WIDTH,
                    PLAYER_PREVIEW_HEIGHT,
                    PLAYER_PREVIEW_SCALE,
                    0.0625F,
                    () -> dummy
            ));
        }

        int inventoryX = hasDummy ? groupStartX + PLAYER_PREVIEW_WIDTH + WIDGET_GAP : groupStartX;
        Map<Integer, ItemStack> items = extractInventoryMap(entry.inventory());
        addRenderableWidget(new DeathInventoryWidget(inventoryX, contentY, items));

        // Create "Done" button
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20)
                .build());
    }

    /**
     * Adapts your DiaryEntry's stored items into the slot-index map expected by DeathInventoryWidget:
     * 0..8 = Hotbar, 9..35 = Main Inventory, 36 = Boots, 37 = Leggings, 38 = Chestplate, 39 = Helmet, 40 = Offhand
     */
    private static Map<Integer, ItemStack> extractInventoryMap(DiaryEntry.InventorySnapshot snapshot) {
        if (snapshot == null || snapshot.slots().isEmpty()) {
            return Map.of();
        }

        // Needed so registry-backed components (enchantments, trims, etc.) resolve properly
        HolderLookup.Provider registries = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : null;
        DynamicOps<JsonElement> ops = registries != null
                ? registries.createSerializationContext(JsonOps.INSTANCE)
                : JsonOps.INSTANCE;

        Map<Integer, ItemStack> map = new HashMap<>(snapshot.slots().size());

        for (DiaryEntry.InventorySnapshot.Slot slot : snapshot.slots()) {
            if (slot.count() <= 0) {
                continue;
            }

            Identifier id = Identifier.tryParse(slot.itemId());
            if (id == null) {
                continue;
            }

            Optional<Holder.Reference<Item>> itemHolder = BuiltInRegistries.ITEM.get(id);
            if (itemHolder.isEmpty()) {
                continue; // Unknown / removed modded item
            }

            ItemStack stack;
            JsonElement rawComponents = slot.components();
            if (rawComponents != null && !rawComponents.isJsonNull()) {
                DataComponentPatch patch = DataComponentPatch.CODEC
                        .parse(ops, rawComponents)
                        .result()
                        .orElse(DataComponentPatch.EMPTY);
                stack = new ItemStack(itemHolder.get(), slot.count(), patch);
            } else {
                stack = new ItemStack(itemHolder.get(), slot.count());
            }

            if (!stack.isEmpty()) {
                map.put(slot.slotNumber(), stack);
            }
        }

        return map;
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
        if (parent != null) {
            parent.setFocused(null);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int bottom = height - FOOTER_HEIGHT;

        // darker middle area
        graphics.blit(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND,
                0, VIEW_TOP, 0, 0, width, bottom - VIEW_TOP, 32, 32);

        // separators
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, VIEW_TOP - 2, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, bottom, 0, 0, width, 2, 32, 2);
    }

    private Component parseDeathMessage() {
        if (minecraft.player == null) return Component.literal("Cause of death unknown");

        return ComponentSerialization.CODEC
                .parse(minecraft.player.registryAccess()
                        .createSerializationContext(JsonOps.INSTANCE), entry.message())
                .result()
                .orElse(Component.literal("Cause of death unknown"));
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
}