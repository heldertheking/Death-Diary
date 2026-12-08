package com.heldertheking.deathdiary.screen;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class DiaryListScreen extends Screen {
    private static final int CARD_WIDTH = 80;
    private static final int CARD_HEIGHT = 96;
    private static final int GAP = 6;
    private static final int TOP = 32;
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd MMM HH:mm").withZone(ZoneId.systemDefault());
    private static final Identifier LIST_BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    private final Screen parent;
    private final List<TombstoneCard> cards = new ArrayList<>();
    private int columns;
    private int visibleRows;
    private int scrollRow;

    public DiaryListScreen(Screen parent) {
        super(Component.literal("Death Diary"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Setup Heading with Title
        StringWidget heading = new StringWidget(title, font);
        heading.setPosition((width - heading.getWidth()) / 2, 12);
        addRenderableWidget(heading);

        // Load Entries
        DiaryStore store = DiarySession.getStore();
        List<DiaryEntry> entries = new ArrayList<>(store != null ? store.load() : List.of());

        columns = Math.max(1, (width - 40 + GAP) / (CARD_WIDTH + GAP));
        visibleRows = Math.max(1, (height - TOP - 34 + GAP) / (CARD_HEIGHT + GAP));

        // Map Buttons for each entry
        if (!entries.isEmpty()) {
            createCards(entries);
        } else {
            var emptyLabel = new StringWidget(Component.literal("No Deaths found"), font);
            emptyLabel.setPosition((width - emptyLabel.getWidth()) / 2, 48);
            addRenderableWidget(emptyLabel);
        }

        // Create "Done" button
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20) // use your Y here
                .build());
    }

    private void createCards(Collection<DiaryEntry> entries) {
        cards.clear();
        entries.forEach(entry -> {
            TombstoneCard card = new TombstoneCard(
                    DeathSprites.INSTANCE.get(entry.cause()),
                    Component.literal(TIME.format(entry.timestamp())),
                    CARD_WIDTH, CARD_HEIGHT,
                    () -> {
                        // TODO: open the details screen here later
                    });
            cards.add(addRenderableWidget(card));
        });
        layoutCards();
    }

    private void layoutCards() {
        int maxScroll = Math.max(0, Mth.positiveCeilDiv(cards.size(), columns) - visibleRows);
        scrollRow = Mth.clamp(scrollRow, 0, maxScroll);
        int left = (width - (columns * (CARD_WIDTH + GAP) - GAP)) / 2;

        for (int i = 0; i < cards.size(); i++) {
            int row = i / columns - scrollRow;
            TombstoneCard card = cards.get(i);
            card.setPosition(left + (i % columns) * (CARD_WIDTH + GAP), TOP + row * (CARD_HEIGHT + GAP));
            card.visible = row >= 0 && row < visibleRows;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scrollRow -= (int) Math.signum(scrollY);
        layoutCards();
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
        parent.setFocused(null);
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int top = 31;              // line under the title
        int bottom = height - 33;  // line above Done

        // darker middle area
        graphics.blit(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND,
                0, top + 2, 0, 0, width, bottom - top - 2, 32, 32);

        // separators
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, top, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, bottom, 0, 0, width, 2, 32, 2);
    }
}