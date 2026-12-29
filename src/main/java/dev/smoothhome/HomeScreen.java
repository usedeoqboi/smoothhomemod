package dev.smoothhome;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

public class HomeScreen extends Screen {
    // 8x8 pixel icons
    private static final String[] PLAYER = {"..####..", "..####..", "..####..", "...##...", ".######.", "########", "########", "########"};
    private static final String[] GLOBE = {"..####..", ".#.##.#.", "#..##..#", "########", "#..##..#", "#..##..#", ".#.##.#.", "..####.."};
    private static final String[] GEAR = {"...##...", ".######.", ".##..##.", "###..###", "###..###", ".##..##.", ".######.", "...##..."};
    private static final String[] POWER = {"...##...", ".#.##.#.", "##.##.##", "##.##.##", "##....##", "##....##", ".##..##.", "..####.."};

    private static final class Tile {
        Button button;
        String label;
        String[] icon;
        int x, y, w, h, color;
        boolean big;
        float hover;
    }

    private final List<Tile> tiles = new ArrayList<>();
    private long start;
    private long last;

    public HomeScreen() {
        super(Component.literal("Home"));
    }

    @Override
    protected void init() {
        tiles.clear();
        int cx = width / 2, top = height / 2 - 40;
        add("Singleplayer", PLAYER, cx - 134, top, 130, 84, 0xFF4ADE80, true,
                () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", GLOBE, cx + 4, top, 130, 84, 0xFF60A5FA, true,
                () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        add("Settings", GEAR, cx - 134, top + 92, 130, 26, 0xFFC084FC, false,
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
        add("Quit Game", POWER, cx + 4, top + 92, 130, 26, 0xFFF87171, false,
                () -> minecraft.stop());
    }

    private void add(String label, String[] icon, int x, int y, int w, int h, int color, boolean big, Runnable action) {
        Tile t = new Tile();
        t.label = label;
        t.icon = icon;
        t.x = x; t.y = y; t.w = w; t.h = h;
        t.color = color;
        t.big = big;
        // addWidget: handles clicks and keyboard, but we draw the tile ourselves
        t.button = addWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, h).build());
        tiles.add(t);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (start == 0) start = System.currentTimeMillis();
        long time = System.currentTimeMillis() - start;
        g.fillGradient(0, 0, width, height, 0xFF0B1026, 0xFF2A1B4A);
        for (int i = 0; i < 70; i++) {
            int x = (int) ((i * 97 + time * (1 + i % 3) / 90) % (width + 4)) - 2;
            int y = (i * 53) % Math.max(1, height);
            int size = 1 + i % 2;
            g.fill(x, y, x + size, y + size, 0x66FFFFFF);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        long now = System.currentTimeMillis();
        float step = last == 0 ? 0f : Math.min(1f, (now - last) / 90f);
        last = now;

        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f - 92);
        g.pose().scale(3f, 3f);
        g.centeredText(font, "MINECRAFT", 0, 0, 0xFFFFFFFF);
        g.pose().popMatrix();

        LocalTime clock = LocalTime.now();
        String greeting = clock.getHour() < 5 ? "Good night" : clock.getHour() < 12 ? "Good morning"
                : clock.getHour() < 18 ? "Good afternoon" : "Good evening";
        g.centeredText(font, greeting + "  -  " + clock.format(DateTimeFormatter.ofPattern("HH:mm")),
                width / 2, height / 2 - 58, 0xFFB9C2FF);

        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            boolean active = t.button.isMouseOver(mouseX, mouseY) || t.button.isFocused();
            t.hover += ((active ? 1f : 0f) - t.hover) * step;

            float p = Math.max(0f, Math.min(1f, (now - start - i * 90) / 500f));
            float eased = 1f - (float) Math.pow(1f - p, 3);
            float offset = (1f - eased) * (height / 2f + 60) - t.hover * 4f;

            g.pose().pushMatrix();
            g.pose().translate(t.x, t.y + offset);
            draw(g, t);
            g.pose().popMatrix();
        }
    }

    private void draw(GuiGraphicsExtractor g, Tile t) {
        int rgb = t.color & 0xFFFFFF;
        g.fill(3, 4, t.w + 3, t.h + 4, 0x55000000);                       // shadow
        g.fill(0, 0, t.w, t.h, 0xE6161B33);                               // card
        g.fill(0, 0, t.w, t.h, ((int) (t.hover * 60) << 24) | rgb);       // hover tint
        g.fill(0, t.h - 2, t.w, t.h, t.color);                            // accent bar
        if (t.hover > 0.05f) {
            int edge = ((int) (t.hover * 255) << 24) | rgb;
            g.fill(0, 0, t.w, 1, edge);
            g.fill(0, 0, 1, t.h, edge);
            g.fill(t.w - 1, 0, t.w, t.h, edge);
        }
        if (t.big) {
            icon(g, t.icon, (t.w - 40) / 2, 14, 5, t.color);
            g.centeredText(font, t.label, t.w / 2, t.h - 20, 0xFFFFFFFF);
        } else {
            icon(g, t.icon, 10, (t.h - 16) / 2, 2, t.color);
            g.centeredText(font, t.label, t.w / 2 + 8, (t.h - 8) / 2, 0xFFFFFFFF);
        }
    }

    private void icon(GuiGraphicsExtractor g, String[] rows, int x, int y, int scale, int color) {
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                if (rows[r].charAt(c) == '#') {
                    g.fill(x + c * scale, y + r * scale, x + (c + 1) * scale, y + (r + 1) * scale, color);
                }
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
