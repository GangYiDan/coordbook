package jikui.coordbook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import jikui.coordbook.net.SharePayload;
import jikui.coordbook.net.TeamWaypoint;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.ArrayList;
import java.util.List;

/** Saved-coordinate list with paging, copy and delete. */
public class CoordBookScreen extends Screen {

    private static final int ROWS = 8;
    private static final int ROW_W = 250;
    private static final int ROW_H = 18;
    private static final int ROW_GAP = 2;
    private static final int BTN_W = 104;
    private static final int GAP = 8;

    private List<BookmarkStore.Entry> entries = new ArrayList<>();
    private int page = 0;
    private int selected = -1;
    private Component status = Component.empty();

    public CoordBookScreen() {
        super(Component.translatable("coordbook.screen.title"));
    }

    @Override
    protected void init() {
        this.entries = BookmarkStore.load();
        this.clearWidgets();

        int totalW = ROW_W + GAP + BTN_W;
        int x0 = (this.width - totalW) / 2;
        int y0 = 56;
        int pages = this.pages();

        for (int i = 0; i < ROWS; i++) {
            final int idx = this.page * ROWS + i;
            if (idx >= this.entries.size()) {
                break;
            }
            BookmarkStore.Entry e = this.entries.get(idx);
            String label = (idx == this.selected ? "\u25b6 " : "") + (idx + 1) + ". "
                    + e.copyText() + "  " + e.shortDimension();
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                this.selected = idx;
                this.rebuild();
            }).bounds(x0, y0 + i * (ROW_H + ROW_GAP), ROW_W, ROW_H).build());
        }

        int bx = x0 + ROW_W + GAP;
        int by = y0;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.save"),
                b -> this.saveCurrent()).bounds(bx, by, BTN_W, ROW_H).build());
        by += ROW_H + ROW_GAP;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.copy"),
                b -> this.copySelected()).bounds(bx, by, BTN_W, ROW_H).build());
        by += ROW_H + ROW_GAP;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.delete"),
                b -> this.deleteSelected()).bounds(bx, by, BTN_W, ROW_H).build());
        by += ROW_H + ROW_GAP;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.share"),
                b -> this.shareCurrent()).bounds(bx, by, BTN_W, ROW_H).build());
        by += ROW_H + ROW_GAP;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.team"),
                b -> Minecraft.getInstance().setScreenAndShow(new TeamWaypointScreen()))
                .bounds(bx, by, BTN_W, ROW_H).build());

        int bottomY = y0 + ROWS * (ROW_H + ROW_GAP) + 6;
        int third = (totalW - 2 * GAP) / 3;
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.prev"),
                b -> {
                    if (this.page > 0) {
                        this.page--;
                        this.rebuild();
                    }
                }).bounds(x0, bottomY, third, ROW_H).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.next"),
                b -> {
                    if (this.page < pages - 1) {
                        this.page++;
                        this.rebuild();
                    }
                }).bounds(x0 + third + GAP, bottomY, third, ROW_H).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("coordbook.button.done"),
                b -> this.onClose()).bounds(x0 + 2 * (third + GAP), bottomY, third, ROW_H).build());
    }

    private int pages() {
        return Math.max(1, (this.entries.size() + ROWS - 1) / ROWS);
    }

    private void rebuild() {
        this.init();
    }

    private void saveCurrent() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            this.status = Component.translatable("coordbook.status.no_player");
            return;
        }
        BookmarkStore.Entry e = new BookmarkStore.Entry(
                player.level().dimension().identifier().toString(),
                player.getX(), player.getY(), player.getZ(),
                player.getYRot(), "");
        List<BookmarkStore.Entry> list = BookmarkStore.load();
        list.add(e);
        BookmarkStore.save(list);
        this.entries = list;
        this.page = this.pages() - 1;
        this.selected = list.size() - 1;
        this.status = Component.translatable("coordbook.status.saved", e.copyText());
        this.rebuild();
    }

    /** Pushes the player's current spot to the server, which puts it on everyone's board. */
    private void shareCurrent() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            this.status = Component.translatable("coordbook.status.no_player");
            this.rebuild();
            return;
        }
        if (!ClientPlayNetworking.canSend(SharePayload.TYPE)) {
            this.status = Component.translatable("coordbook.status.singleplayer");
            this.rebuild();
            return;
        }
        String name = "";
        if (this.selected >= 0 && this.selected < this.entries.size()) {
            name = this.entries.get(this.selected).name();
        }
        if (name == null || name.isBlank()) {
            name = String.format("%.0f, %.0f", player.getX(), player.getZ());
        }
        TeamWaypoint w = new TeamWaypoint("", name,
                player.level().dimension().identifier().toString(),
                player.getX(), player.getY(), player.getZ());
        ClientPlayNetworking.send(new SharePayload(w.encode()));
        this.status = Component.translatable("coordbook.status.shared", name);
        this.rebuild();
    }

    private void copySelected() {
        if (this.selected < 0 || this.selected >= this.entries.size()) {
            this.status = Component.translatable("coordbook.status.no_selection");
            return;
        }
        BookmarkStore.Entry e = this.entries.get(this.selected);
        String text = e.copyText();
        try {
            Minecraft.getInstance().keyboardHandler.setClipboard(text);
            this.status = Component.translatable("coordbook.status.copied", text);
        } catch (Exception ex) {
            this.status = Component.translatable("coordbook.status.copy_failed");
        }
        this.rebuild();
    }

    private void deleteSelected() {
        if (this.selected < 0 || this.selected >= this.entries.size()) {
            this.status = Component.translatable("coordbook.status.no_selection");
            return;
        }
        BookmarkStore.Entry removed = this.entries.remove(this.selected);
        BookmarkStore.save(this.entries);
        this.status = Component.translatable("coordbook.status.deleted", removed.copyText());
        if (this.selected >= this.entries.size()) {
            this.selected = this.entries.size() - 1;
        }
        if (this.page > this.pages() - 1) {
            this.page = this.pages() - 1;
        }
        this.rebuild();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);

        Component count = Component.translatable("coordbook.screen.count", this.entries.size());
        graphics.centeredText(this.font, count, this.width / 2, 34, 0xFFA0A0A0);

        if (this.entries.isEmpty()) {
            graphics.centeredText(this.font, Component.translatable("coordbook.empty"),
                    this.width / 2, 64, 0xFF808080);
        } else {
            Component pageLabel = Component.translatable("coordbook.screen.page",
                    this.page + 1, this.pages());
            graphics.centeredText(this.font, pageLabel,
                    this.width / 2, 46, 0xFF808080);
        }

        int bottomY = 56 + ROWS * (ROW_H + ROW_GAP) + 6 + ROW_H + 6;
        if (!this.status.getString().isEmpty()) {
            graphics.centeredText(this.font, this.status, this.width / 2, bottomY, 0xFF7FD97F);
        }
    }
}
