package com.example.versionmenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Простое контекстное меню, рисуемое поверх любого экрана. */
public class ContextMenu {
    private record Item(Supplier<Text> label, Runnable action) {}

    private static final int ITEM_H = 16;
    private static final int PAD = 4;

    private final List<Item> items = new ArrayList<>();
    private boolean open = false;
    private int x, y, w;

    public void addItem(Supplier<Text> label, Runnable action) {
        items.add(new Item(label, action));
    }

    public boolean isOpen() { return open; }
    public void close() { open = false; }

    public void open(int px, int py) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int maxW = 0;
        for (Item it : items) maxW = Math.max(maxW, tr.getWidth(it.label().get()));
        w = maxW + PAD * 2 + 4;
        int h = items.size() * ITEM_H + PAD * 2;

        var window = MinecraftClient.getInstance().getWindow();
        x = Math.min(px, window.getScaledWidth() - w - 2);
        y = Math.min(py, window.getScaledHeight() - h - 2);
        open = true;
    }

    public void render(DrawContext ctx, int mouseX, int mouseY) {
        if (!open) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int h = items.size() * ITEM_H + PAD * 2;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 400); // поверх всего
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        ctx.fill(x, y, x + w, y + h, 0xF0202020);

        for (int i = 0; i < items.size(); i++) {
            int iy = y + PAD + i * ITEM_H;
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= iy && mouseY < iy + ITEM_H;
            if (hover) ctx.fill(x + 1, iy, x + w - 1, iy + ITEM_H, 0xFF4A4A8A);
            ctx.drawTextWithShadow(tr, items.get(i).label().get(), x + PAD, iy + 4, 0xFFFFFF);
        }
        ctx.getMatrices().pop();
    }

    /** @return true, если клик попал в меню и был "съеден". */
    public boolean click(double mx, double my) {
        if (!open) return false;
        int h = items.size() * ITEM_H + PAD * 2;
        boolean inside = mx >= x && mx < x + w && my >= y && my < y + h;
        if (inside) {
            int idx = (int) ((my - y - PAD) / ITEM_H);
            if (idx >= 0 && idx < items.size()) items.get(idx).action().run();
        }
        open = false;
        return inside;
    }
}
