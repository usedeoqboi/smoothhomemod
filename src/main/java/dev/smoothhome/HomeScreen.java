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
    private final List<Button> buttons = new ArrayList<>();
    private long start;

    public HomeScreen() {
        super(Component.literal("Home"));
    }

    @Override
    protected void init() {
        buttons.clear();
        add("Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        add("Options", () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
        add("Quit", () -> minecraft.stop());
    }

    private void add(String label, Runnable action) {
        int y = height / 2 - 20 + buttons.size() * 26;
        buttons.add(addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(width / 2 - 90, y, 180, 22).build()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (start == 0) start = System.currentTimeMillis(); // animate from first frame, not construction
        g.fillGradient(0, 0, width, height, 0xFF0B1026, 0xFF2A1B4A);
        long time = System.currentTimeMillis() - start;
        for (int i = 0; i < 70; i++) {
            int x = (int) ((i * 97 + time * (1 + i % 3) / 90) % (width + 4)) - 2;
            int y = (i * 53) % Math.max(1, height);
            int size = 1 + i % 2;
            g.fill(x, y, x + size, y + size, 0x66FFFFFF);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long time = System.currentTimeMillis() - start;
        for (int i = 0; i < buttons.size(); i++) {
            float t = Math.max(0f, Math.min(1f, (time - i * 80) / 450f));
            float eased = 1f - (float) Math.pow(1f - t, 3);
            Button b = buttons.get(i);
            b.setAlpha(eased);
            b.setY(height / 2 - 20 + i * 26 + Math.round((1f - eased) * 30));
        }
        super.extractRenderState(g, mouseX, mouseY, delta);

        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f - 75);
        g.pose().scale(3f, 3f);
        g.centeredText(font, "MINECRAFT", 0, 0, 0xFFFFFFFF);
        g.pose().popMatrix();

        String clock = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        g.centeredText(font, clock, width / 2, height / 2 - 40, 0xFFB9C2FF);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
