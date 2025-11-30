package com.azalea.azaleaui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class IslandHud {
    public static final IslandHud INSTANCE = new IslandHud();

    // 位置枚举 (保留在这里)
    public enum Position { TOP_CENTER, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    // (原有的颜色常量移除，完全依赖 Config)

    // 🎨 装饰色 (固定)
    private static final int C_FLOWER_CENTER = 0xFFFFDD00;
    private static final int C_LEAF_DARK = 0xFF436928;
    private static final int C_LEAF_LIGHT = 0xFF5E9D34;
    private static final int C_VINE = 0xFF2D4218;
    private static final int COLOR_SHADOW = 0x15000000;

    // 📐 布局常量
    private static final float ROW_HEIGHT = 20f;
    private static final float PADDING_OUTER = 5f;
    private static final float MIN_WIDTH = 64f;
    private static final float EDGE_MARGIN_X = 5f;

    private static final int MAX_Display_ITEMS = 6;
    private static final long ITEM_LIFETIME = 3500L;

    private final Queue<ItemStack> pendingQueue = new LinkedList<>();
    private long lastDequeueTime = 0;

    private float currentW = MIN_WIDTH;
    private float currentH = 0f;

    private final List<DisplayEntry> activeEntries = new ArrayList<>();

    private static class DisplayEntry {
        ItemStack stack;
        int count;
        long addTime;
        float expandProgress;
        float bounceScale;

        DisplayEntry(ItemStack stack) {
            this.stack = stack;
            this.count = stack.getCount();
            this.addTime = System.currentTimeMillis();
            this.expandProgress = 0f;
            this.bounceScale = 1f;
        }
    }

    public void onPickup(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() <= 0) return;
        long now = System.currentTimeMillis();
        for (DisplayEntry entry : activeEntries) {
            if (ItemStack.canCombine(entry.stack, stack)) {
                entry.count += stack.getCount();
                entry.stack.setCount(entry.count);
                entry.addTime = now;
                entry.bounceScale = 1.15f;
                return;
            }
        }
        for (ItemStack queuedStack : pendingQueue) {
            if (ItemStack.canCombine(queuedStack, stack)) {
                queuedStack.increment(stack.getCount());
                return;
            }
        }
        pendingQueue.add(stack);
    }

    public void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) return;

        // --- 读取配置 ---
        AzaleaConfig config = AzaleaConfig.INSTANCE;
        int colorBg = config.getFinalBackgroundColor();
        int colorBorder = config.getFinalBorderColor();
        int colorAccent = config.getFinalAccentColor();
        Position pos = config.position; // 获取当前选择的位置

        long now = System.currentTimeMillis();
        TextRenderer tr = client.textRenderer;
        float frameTime = client.getLastFrameDuration() * 0.2f;

        // 调度逻辑
        if (!pendingQueue.isEmpty()) {
            long interval = pendingQueue.size() > 5 ? 120 : 500;
            if (now - lastDequeueTime > interval) {
                ItemStack nextStack = pendingQueue.poll();
                if (nextStack != null) {
                    activeEntries.add(0, new DisplayEntry(nextStack));
                    if (activeEntries.size() > MAX_Display_ITEMS) {
                        activeEntries.remove(activeEntries.size() - 1);
                    }
                    lastDequeueTime = now;
                }
            }
        }

        // 清理与动画
        Iterator<DisplayEntry> iterator = activeEntries.iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().addTime > ITEM_LIFETIME) iterator.remove();
        }

        float targetW = 0f;
        float contentTotalHeight = 0f;

        if (!activeEntries.isEmpty()) {
            float maxEntryWidth = 0f;
            for (DisplayEntry entry : activeEntries) {
                entry.expandProgress = MathHelper.lerp(frameTime * 0.8f, entry.expandProgress, 1f);
                entry.bounceScale = MathHelper.lerp(frameTime * 1.5f, entry.bounceScale, 1f);

                float easedProgress = easeOutCubic(entry.expandProgress);
                float currentEntryHeight = ROW_HEIGHT * easedProgress;
                contentTotalHeight += currentEntryHeight;

                String name = entry.stack.getName().getString();
                String countStr = "+" + entry.count;
                float w = 16 + 4 + tr.getWidth(name) + 6 + tr.getWidth(countStr) + 4;
                if (w > maxEntryWidth) maxEntryWidth = w;
            }

            float calculatedH = contentTotalHeight + (PADDING_OUTER * 2);
            targetW = maxEntryWidth + (PADDING_OUTER * 2);
            if (targetW < MIN_WIDTH) targetW = MIN_WIDTH;

            currentW = MathHelper.lerp(frameTime * 0.8f, currentW, targetW);
            currentH = MathHelper.lerp(frameTime * 1.2f, currentH, calculatedH);
        } else {
            currentW = MathHelper.lerp(frameTime * 1.5f, currentW, 0f);
            currentH = MathHelper.lerp(frameTime * 1.5f, currentH, 0f);
        }

        if (currentH < 4f) return;

        // --- 坐标计算 (使用 Config 中的 pos) ---
        int screenW = context.getScaledWindowWidth();
        int screenH = context.getScaledWindowHeight();
        float x = 0, y = 0;

        switch (pos) {
            case BOTTOM_LEFT: x = EDGE_MARGIN_X; y = screenH - currentH - 4f; break;
            case BOTTOM_RIGHT: x = screenW - EDGE_MARGIN_X - currentW; y = screenH - currentH - 4f; break;
            case TOP_LEFT: x = EDGE_MARGIN_X; y = EDGE_MARGIN_X; break;
            case TOP_RIGHT: x = screenW - EDGE_MARGIN_X - currentW; y = EDGE_MARGIN_X; break;
            case TOP_CENTER: x = (screenW - currentW)/2f; y = EDGE_MARGIN_X; break;
        }

        // 渲染
        renderSmoothRect(context, x + 2, y + 2, currentW, currentH, COLOR_SHADOW);
        renderSmoothRect(context, x, y, currentW, currentH, colorBg);

        float widthProgress = MathHelper.clamp(currentW / (targetW > 1 ? targetW : 1), 0f, 1f);
        if (config.showDecorations && widthProgress > 0.8f) {
            renderDecorations(context, x, y, currentW, currentH, widthProgress, colorAccent);
        }

        renderBorder(context, x, y, currentW, currentH, colorBorder);

        if (widthProgress > 0.6f) {
            float listY = y + PADDING_OUTER;
            float enterAlpha = (widthProgress - 0.6f) / 0.4f;

            for (DisplayEntry entry : activeEntries) {
                float easedProgress = easeOutCubic(entry.expandProgress);
                float currentEntryHeight = ROW_HEIGHT * easedProgress;

                if (entry.expandProgress > 0.05f) {
                    float lifeLeft = ITEM_LIFETIME - (now - entry.addTime);
                    float lifeAlpha = lifeLeft < 500 ? (lifeLeft / 500f) : 1f;
                    float finalAlpha = MathHelper.clamp(enterAlpha * lifeAlpha * entry.expandProgress, 0f, 1f);

                    if (finalAlpha > 0.05f) {
                        renderEntry(context, client, tr, entry, x + PADDING_OUTER, listY, currentW - PADDING_OUTER*2, currentEntryHeight, finalAlpha, easedProgress, entry.bounceScale, colorAccent);
                    }
                }
                listY += currentEntryHeight;
            }
        }
    }

    private float easeOutCubic(float x) { return 1f - (float)Math.pow(1 - x, 3); }

    private void renderDecorations(DrawContext context, float x, float y, float w, float h, float alpha, int flowerColor) {
        int a = (int)(alpha * 255);
        if (a < 10) return;
        int petalColor = 0xFF000000 | (flowerColor & 0x00FFFFFF);
        drawPixel(context, x - 1, y + 2, C_VINE);
        drawPixel(context, x - 2, y + 1, C_VINE);
        drawPixel(context, x - 3, y - 1, C_LEAF_DARK);
        drawPixel(context, x - 4, y + 2, C_LEAF_LIGHT);
        drawPixel(context, x - 2, y - 2, petalColor);
        drawPixel(context, x - 3, y - 1, petalColor);
        drawPixel(context, x - 1, y - 1, petalColor);
        drawPixel(context, x - 2, y, petalColor);
        drawPixel(context, x - 2, y - 1, C_FLOWER_CENTER);
        if (h > 15) {
            float bx = x + w;
            float by = y + h;
            drawPixel(context, bx, by - 4, C_LEAF_LIGHT);
            drawPixel(context, bx + 1, by - 3, C_LEAF_DARK);
            drawPixel(context, bx + 2, by - 2, C_LEAF_LIGHT);
            drawPixel(context, bx + 1, by - 1, C_VINE);
            drawPixel(context, bx + 2, by, C_LEAF_DARK);
            drawPixel(context, bx + 3, by - 3, petalColor);
        }
    }

    private void drawPixel(DrawContext context, float x, float y, int color) {
        context.fill((int)x, (int)y, (int)x + 2, (int)y + 2, color);
    }

    private void renderEntry(DrawContext context, MinecraftClient client, TextRenderer tr,
                             DisplayEntry entry, float x, float y, float w, float h, float alpha, float scaleProgress, float bounceScale, int accentColor) {
        float midY = y + h / 2f;
        int alphaInt = (int)(alpha * 255);
        int colorText = (alphaInt << 24) | 0xFFFFFF;
        int colorAccent = (alphaInt << 24) | (accentColor & 0x00FFFFFF);

        context.getMatrices().push();
        float finalScale = MathHelper.clamp(scaleProgress, 0f, 1f) * bounceScale;
        context.getMatrices().translate(x + 8, midY, 0);
        context.getMatrices().scale(finalScale, finalScale, 1f);
        context.getMatrices().translate(-(x + 8), -midY, 0);

        context.drawItem(entry.stack, (int)x, (int)(midY - 8));

        if (alpha > 0.1f) {
            String countStr = "+" + entry.count;
            int countW = tr.getWidth(countStr);
            float textY = midY - 4;
            context.drawText(tr, Text.of(countStr), (int)(x + w - countW), (int)textY, colorAccent, true);

            String name = entry.stack.getName().getString();
            float maxNameW = w - 20 - countW - 4;
            if (maxNameW > 0) {
                if (tr.getWidth(name) > maxNameW) name = tr.trimToWidth(name, (int)maxNameW) + "..";
                context.drawText(tr, Text.of(name), (int)(x + 20), (int)textY, colorText, true);
            }
        }
        context.getMatrices().pop();
    }

    private void renderSmoothRect(DrawContext context, float x, float y, float w, float h, int color) {
        if (w < 6 || h < 6) return;
        float r = 5f;
        int xi = (int)x; int yi = (int)y; int wi = (int)w; int hi = (int)h;
        context.fill(xi + (int)r, yi, xi + wi - (int)r, yi + hi, color);
        context.fill(xi, yi + (int)r, xi + wi, yi + hi - (int)r, color);
        context.fill(xi+1, yi+1, xi+2, yi+2, color);
        context.fill(xi+wi-2, yi+1, xi+wi-1, yi+2, color);
        context.fill(xi+1, yi+hi-2, xi+2, yi+hi-1, color);
        context.fill(xi+wi-2, yi+hi-2, xi+wi-1, yi+hi-1, color);
    }

    private void renderBorder(DrawContext context, float x, float y, float w, float h, int color) {
        if (w < 6 || h < 6) return;
        int xi = (int)x; int yi = (int)y; int wi = (int)w; int hi = (int)h;
        context.fill(xi + 2, yi, xi + wi - 2, yi + 1, color);
        context.fill(xi + 2, yi + hi - 1, xi + wi - 2, yi + hi, color);
        context.fill(xi, yi + 2, xi + 1, yi + hi - 2, color);
        context.fill(xi + wi - 1, yi + 2, xi + wi, yi + hi - 2, color);
        context.fill(xi + 1, yi + 1, xi + 2, yi + 2, color);
        context.fill(xi + wi - 2, yi + 1, xi + wi - 1, yi + 2, color);
        context.fill(xi + 1, yi + hi - 2, xi + 2, yi + hi - 1, color);
        context.fill(xi + wi - 2, yi + hi - 2, xi + wi - 1, yi + hi - 1, color);
    }
}