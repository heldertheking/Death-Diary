package com.heldertheking.deathdiary.gui.screen;

import com.heldertheking.deathdiary.Constants;
import com.heldertheking.deathdiary.diary.DiaryEntry;
import com.heldertheking.deathdiary.diary.DiarySession;
import com.heldertheking.deathdiary.diary.DiaryStore;
import com.heldertheking.deathdiary.gui.sprite.TombstoneSpriteManager;
import com.heldertheking.deathdiary.gui.widget.TombstoneCard;
import com.mojang.blaze3d.platform.InputConstants;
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
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DiaryGridViewScreen extends Screen {
    private static final int SCREEN_HEADER_HEIGHT = 33;
    private static final int SCREEN_FOOTER_HEIGHT = 33;
    private static final int SCREEN_GRID_PADDING = 5; // First & Last row padding
    private static final int SCREEN_GRID_GAP = 6;

    // Scrollbar constants
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLL_SPEED = 20;

    // Card constants
    private static final int CARD_HEIGHT = 96;
    private static final int CARD_WIDTH = 80;

    // Textures & Widgets
    private static final Identifier TEXTURE_LIST_BACKGROUND = Identifier
            .withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
    private static final Identifier TEXTURE_SCROLLER = Identifier
            .withDefaultNamespace("widget/scroller_background");
    private static final Identifier WIDGET_SCROLLER = Identifier
            .withDefaultNamespace("widget/scroller");

    // Variables
    private final Screen parent;
    private final List<TombstoneCard> cards = new ArrayList<>();
    private int columns;

    // Scroller state
    private double scroll;
    private boolean isDraggingScrollbar;

    public DiaryGridViewScreen(Screen parent) {
        super(Component.translatable("screen.grid_view.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        StringWidget titleWidget = new StringWidget(title, font);
        titleWidget.setPosition(centerX(titleWidget.getWidth()), 12);
        addRenderableWidget(titleWidget);

        DiaryStore store = DiarySession.getStore();
        List<DiaryEntry> entries = loadEntries(store);

        columns = Math.max(1, (width - 40 + SCREEN_GRID_GAP) / (CARD_WIDTH + SCREEN_GRID_GAP));

        cards.clear();
        entries.stream()
                .map(this::createTombstoneCard)
                .map(this::addWidget)
                .forEach(cards::add);

        if (entries.isEmpty()) {
            StringWidget emptyLabel = new StringWidget(Component.translatable("screen.grid_view.empty"), font);
            emptyLabel.setPosition(centerX(emptyLabel.getWidth()), 48);
            addRenderableWidget(emptyLabel);
        }

        Button doneButton = Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
                .bounds(centerX(200), height - 26, 200, 20)
                .build();
        addRenderableWidget(doneButton);

        layoutCards();
    }

    private List<DiaryEntry> loadEntries(@Nullable DiaryStore store) {
        return store != null ? store.load().stream().toList() : List.of();
    }

    private TombstoneCard createTombstoneCard(DiaryEntry entry) {
        return new TombstoneCard(
                0, 0, CARD_WIDTH, CARD_HEIGHT,
                Component.literal(Constants.TIME_FORMATTER.format(entry.timestamp())),
                TombstoneSpriteManager.INSTANCE.get(entry.cause()),
                () -> Minecraft.getInstance().setScreenAndShow(new DiaryDetailsViewScreen(this, entry))
        );
    }

    private void layoutCards() {
        scroll = Mth.clamp(scroll, 0, maxScroll());
        int viewBottom = height - SCREEN_FOOTER_HEIGHT;
        int gridWidth = columns * (CARD_WIDTH + SCREEN_GRID_GAP) - SCREEN_GRID_GAP;
        int gridLeft = centerX(gridWidth);

        for (int i = 0; i < cards.size(); i++) {
            TombstoneCard card = cards.get(i);
            int x = gridLeft + (i % columns) * (CARD_WIDTH + SCREEN_GRID_GAP);
            int y = SCREEN_HEADER_HEIGHT + SCREEN_GRID_PADDING + (i / columns) * (CARD_HEIGHT + SCREEN_GRID_GAP) - (int) scroll;

            card.setPosition(x, y);
            card.setClip(SCREEN_HEADER_HEIGHT, viewBottom);
            card.visible = y + CARD_HEIGHT > SCREEN_HEADER_HEIGHT && y < viewBottom;
        }
    }

    private int centerX(int componentWidth) {
        return (width - componentWidth) / 2;
    }

    // ===========================
    //      Scrollbar Helpers
    // ===========================

    private int viewHeight() {
        return height - SCREEN_HEADER_HEIGHT - SCREEN_FOOTER_HEIGHT;
    }

    private int maxScroll() {
        if (cards.isEmpty()) return 0;
        int rows = Mth.positiveCeilDiv(cards.size(), columns);
        int contentHeight = rows * (CARD_HEIGHT + SCREEN_GRID_GAP) - SCREEN_GRID_GAP + SCREEN_GRID_PADDING * 2;
        return Math.max(0, contentHeight - viewHeight());
    }

    private void setScroll(double value) {
        scroll = Mth.clamp(value, 0, maxScroll());
        layoutCards();
    }

    private record Scrollbar(int x, int thumbY, int thumbHeight, int trackHeight) {}

    private Scrollbar scrollbar() {
        int viewH = viewHeight();
        int max = maxScroll();
        int contentHeight = viewH + max;

        int gridWidth = columns * (CARD_WIDTH + SCREEN_GRID_GAP) - SCREEN_GRID_GAP;
        int gridRight = centerX(gridWidth) + gridWidth;
        int x = Math.min(width - SCROLLBAR_WIDTH - 2, gridRight + 8);

        int thumbH = Math.clamp((long) viewH * viewH / Math.max(1, contentHeight), 32, viewH);
        int trackH = Math.max(1, viewH - thumbH);
        int thumbY = SCREEN_HEADER_HEIGHT + (int) (scroll * trackH / Math.max(1, max));

        return new Scrollbar(x, thumbY, thumbH, trackH);
    }

    // =======================
    //      Input Methods
    // =======================

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        setScroll(scroll - scrollY * SCROLL_SPEED);
        return true;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (maxScroll() > 0 && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            Scrollbar bar = scrollbar();
            int viewBottom = height - SCREEN_FOOTER_HEIGHT;
            boolean onScrollbar = event.x() >= bar.x && event.x() < bar.x + SCROLLBAR_WIDTH
                    && event.y() >= SCREEN_HEADER_HEIGHT && event.y() < viewBottom;

            if (onScrollbar) {
                isDraggingScrollbar = true;
                if (event.y() < bar.thumbY || event.y() >= bar.thumbY + bar.thumbHeight) {
                    setScroll((event.y() - SCREEN_HEADER_HEIGHT - bar.thumbHeight / 2.0) / bar.trackHeight * maxScroll());
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        if (isDraggingScrollbar) {
            setScroll(scroll + dragY * maxScroll() / scrollbar().trackHeight);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        isDraggingScrollbar = false;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        // Plain setScreen (like vanilla) instead of setScreenAndShow, which forces an extra frame render mid-input
        minecraft.gui.setScreen(parent);
        if (parent != null) {
            parent.setFocused(null);
        }
    }

    // ===========================
    //      Rendering Methods
    // ===========================

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.enableScissor(0, SCREEN_HEADER_HEIGHT, width, height - SCREEN_FOOTER_HEIGHT);
        for (TombstoneCard card : cards) {
            card.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
        graphics.disableScissor();

        if (maxScroll() > 0) {
            Scrollbar bar = scrollbar();
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TEXTURE_SCROLLER,
                    bar.x, SCREEN_HEADER_HEIGHT, SCROLLBAR_WIDTH, viewHeight());
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, WIDGET_SCROLLER,
                    bar.x, bar.thumbY, SCROLLBAR_WIDTH, bar.thumbHeight);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        int viewBottom = height - SCREEN_FOOTER_HEIGHT;

        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_LIST_BACKGROUND,
                0, SCREEN_HEADER_HEIGHT, 0, 0, width, viewHeight(), 32, 32);

        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR,
                0, SCREEN_HEADER_HEIGHT - 2, 0, 0, width, 2, 32, 2);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_FOOTER_SEPARATOR,
                0, viewBottom, 0, 0, width, 2, 32, 2);
    }
}