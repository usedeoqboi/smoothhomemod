package dev.smoothhome;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Backdrop {
    public static void draw(GuiGraphicsExtractor g, int width, int height) {
        long time = System.currentTimeMillis() % 100_000_000L;
        g.fillGradient(0, 0, width, height, 0xFF0B1026, 0xFF2A1B4A);
        for (int i = 0; i < 70; i++) {
            int x = (int) ((i * 97 + time * (1 + i % 3) / 90) % (width + 4)) - 2;
            int y = (i * 53) % Math.max(1, height);
            int size = 1 + i % 2;
            g.fill(x, y, x + size, y + size, 0x66FFFFFF);
        }
    }
}
