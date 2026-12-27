package jikui.coordbook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only board of everything the team has shared: paging, copy. */
public class TeamWaypointScreen extends Screen {

    private static final int ROWS = 9;
    private static final int ROW_W = 280;
    private static final int ROW_H = 18;
    private static final int ROW_GAP = 2;
    private static final int GAP = 8;

    private int page = 0;
    private int selected = -1;
    private Component status = Component.empty();

    public TeamWaypointScreen() {
        super(Component.translatable("coordbook.team.title"));
    }

    @Override
    protected void init() {
        this.clearWidgets();
        var points = ClientTeamCache.get();
        int x0 = (this.width - ROW_W) / 2;
        int y0 = 60;

        for (int i = 0; i < ROWS; i++) {
            final int idx = this.page * ROWS + i;
            if (idx >= points.size()) {
                break;
            }
            var w = points.get(idx);
            String label = (idx == this.selected ? "\u25b6 " : "") + (idx + 1) + ". "
                    + w.name() + "  " + w.pretty() + "  @" + w.owner();
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                this.selected = idx;
                this.rebuild();
            }).bounds(x0, y0 + i * (ROW_H + ROW_GAP), ROW_W, ROW_H).build());
        }

        int bottomY = y0 + ROWS * (ROW_H + ROW_GAP) + 8;
        int third = (ROW_W - 2 * GAP) / 3;
        this.addRenderableWidget(Button.builder(Component.translatable("coordbook.button.prev"), b -> {
            if (this.page > 0) {
                this.page--;
                this.rebuild();
            }
        }).bounds(x0, bottomY, third, ROW_H).build());
        this.addRenderableWidget(Button.builder(Component.translatable("coordbook.team.copy"), b -> this.copy())
                .bounds(x0 + third + GAP, bottomY, third, ROW_H).build());
        this.addRenderableWidget(Button.builder(Component.translatable("coordbook.button.next"), b -> {
            if (this.page < this.pages() - 1) {
                this.page++;
                this.rebuild();
            }
        }).bounds(x0 + 2 * (third + GAP), bottomY, third, ROW_H).build());

        this.addRenderableWidget(Button.builder(Component.translatable("coordbook.button.done"), b -> this.onClose())
                .bounds(x0 + ROW_W / 2 - 52, bottomY + ROW_H + 8, 104, ROW_H).build());
    }

    private int pages() {
        return Math.max(1, (ClientTeamCache.get().size() + ROWS - 1) / ROWS);
    }

    private void rebuild() {
        this.init();
    }

    private void copy() {
        var points = ClientTeamCache.get();
        if (this.selected < 0 || this.selected >= points.size()) {
            this.status = Component.translatable("coordbook.status.no_selection");
            this.rebuild();
            return;
        }
        var w = points.get(this.selected);
        String text = w.pretty();
        try {
            Minecraft.getInstance().keyboardHandler.setClipboard(text);
            this.status = Component.translatable("coordbook.status.copied", text);
        } catch (Exception e) {
            this.status = Component.translatable("coordbook.status.copy_failed");
        }
        this.rebuild();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        var points = ClientTeamCache.get();
        graphics.centeredText(this.font, Component.translatable("coordbook.team.count", points.size()),
                this.width / 2, 34, 0xFFA0A0A0);
        graphics.centeredText(this.font,
                Component.translatable("coordbook.team.page", this.page + 1, this.pages()),
                this.width / 2, 46, 0xFF808080);
        if (points.isEmpty()) {
            graphics.centeredText(this.font, Component.translatable("coordbook.team.empty"),
                    this.width / 2, 68, 0xFF808080);
        }
        int sy = 60 + ROWS * (ROW_H + ROW_GAP) + 8 + ROW_H + 8 + ROW_H + 6;
        if (!this.status.getString().isEmpty()) {
            graphics.centeredText(this.font, this.status, this.width / 2, sy, 0xFF7FD97F);
        }
    }
}
