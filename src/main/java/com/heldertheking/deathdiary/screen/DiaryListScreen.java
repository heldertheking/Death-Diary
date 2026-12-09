package com.heldertheking.deathdiary.screen;

import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.heldertheking.deathdiary.screen.widget.TombstoneCard;
import com.heldertheking.deathdiary.screen.sprite.TombstoneSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DiaryListScreen extends Screen {
    private static final int CARD_WIDTH = 80;
    private static final int CARD_HEIGHT = 96;
    private static final int GAP = 6;
    private static final int PADDING = 5;        // space above the first and below the last row
    private static final int VIEW_TOP = 33;      // just under the header separator
    private static final int FOOTER_HEIGHT = 33;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLL_SPEED = 20;  // pixels per wheel step
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd MMM HH:mm").withZone(ZoneId.systemDefault());
    private static final Identifier LIST_BACKGROUND =
            Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
    private static final Identifier SCROLLER =
            Identifier.withDefaultNamespace("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND =
            Identifier.withDefaultNamespace("widget/scroller_background");

    private final Screen parent;
    private final List<TombstoneCard> cards = new ArrayList<>();
    private int columns;
    private double scroll;
    private boolean draggingScrollbar;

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

        // Load Entries, newest first
        DiaryStore store = DiarySession.getStore();
        List<DiaryEntry> entries = store != null ? store.load().reversed() : List.of();

        columns = Math.max(1, (width - 40 + GAP) / (CARD_WIDTH + GAP));

        // Map Buttons for each entry
        cards.clear();
        if (!entries.isEmpty()) {
            createCards(entries);
        } else {
            var emptyLabel = new StringWidget(Component.literal("No Deaths found"), font);
            emptyLabel.setPosition((width - emptyLabel.getWidth()) / 2, 48);
            addRenderableWidget(emptyLabel);
        }

        // Create "Done" button
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20)
                .build());

        layoutCards();
    }

    private void createCards(List<DiaryEntry> entries) {
        for (DiaryEntry entry : entries) {
            TombstoneCard card = new TombstoneCard(
                    TombstoneSprites.INSTANCE.get(entry.cause()),
                    Component.literal(TIME.format(entry.timestamp())),
                    CARD_WIDTH, CARD_HEIGHT,
                    () -> Minecraft.getInstance().setScreenAndShow(new DiaryDetailsScreen(this, entry)));
            // addWidget: receives input, but we draw it ourselves so it can be clipped
            cards.add(addWidget(card));
        }
    }

    // --- scroll math ---

    private int viewBottom() {
        return height - FOOTER_HEIGHT;
    }

    private int viewHeight() {
        return viewBottom() - VIEW_TOP;
    }

    private int contentHeight() {
        if (cards.isEmpty()) return 0;
        int rows = Mth.positiveCeilDiv(cards.size(), columns);
        return rows * (CARD_HEIGHT + GAP) - GAP + PADDING * 2;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - viewHeight());
    }

    private int gridLeft() {
        return (width - (columns * (CARD_WIDTH + GAP) - GAP)) / 2;
    }

    private int scrollbarX() {
        int gridRight = gridLeft() + columns * (CARD_WIDTH + GAP) - GAP;
        return Math.min(width - SCROLLBAR_WIDTH - 2, gridRight + 8);
    }

    private int thumbHeight() {
        int proportional = viewHeight() * viewHeight() / Math.max(1, contentHeight());
        return Math.clamp(proportional, 32, viewHeight());
    }

    private int thumbY() {
        return VIEW_TOP + (int) (scroll * (viewHeight() - thumbHeight()) / Math.max(1, maxScroll()));
    }

    private void setScroll(double value) {
        scroll = Mth.clamp(value, 0, maxScroll());
        layoutCards();
    }

    private void layoutCards() {
        scroll = Mth.clamp(scroll, 0, maxScroll());
        int left = gridLeft();

        for (int i = 0; i < cards.size(); i++) {
            TombstoneCard card = cards.get(i);
            int x = left + (i % columns) * (CARD_WIDTH + GAP);
            int y = VIEW_TOP + PADDING + (i / columns) * (CARD_HEIGHT + GAP) - (int) scroll;

            card.setPosition(x, y);
            card.setClip(VIEW_TOP, viewBottom());
            card.visible = y + CARD_HEIGHT > VIEW_TOP && y < viewBottom();
        }
    }

    // --- input ---

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        setScroll(scroll - scrollY * SCROLL_SPEED);
        return true;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        boolean onScrollbar = maxScroll() > 0 && event.button() == 0
                && event.x() >= scrollbarX() && event.x() < scrollbarX() + SCROLLBAR_WIDTH
                && event.y() >= VIEW_TOP && event.y() < viewBottom();

        if (onScrollbar) {
            draggingScrollbar = true;
            // clicking the track outside the handle jumps there
            if (event.y() < thumbY() || event.y() >= thumbY() + thumbHeight()) {
                double track = Math.max(1, viewHeight() - thumbHeight());
                setScroll((event.y() - VIEW_TOP - thumbHeight() / 2.0) / track * maxScroll());
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        if (draggingScrollbar) {
            double track = Math.max(1, viewHeight() - thumbHeight());
            setScroll(scroll + dragY * maxScroll() / track);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        draggingScrollbar = false;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
        parent.setFocused(null);
    }

    // --- drawing ---

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.enableScissor(0, VIEW_TOP, width, viewBottom());
        for (TombstoneCard card : cards) {
            card.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
        graphics.disableScissor();

        if (maxScroll() > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND,
                    scrollbarX(), VIEW_TOP, SCROLLBAR_WIDTH, viewHeight());
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER,
                    scrollbarX(), thumbY(), SCROLLBAR_WIDTH, thumbHeight());
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int top = VIEW_TOP - 2;     // line under the title
        int bottom = viewBottom();  // line above Done

        // darker middle area
        graphics.blit(RenderPipelines.GUI_TEXTURED, LIST_BACKGROUND,
                0, VIEW_TOP, 0, 0, width, viewHeight(), 32, 32);

        // separators
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, top, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, bottom, 0, 0, width, 2, 32, 2);
    }
}