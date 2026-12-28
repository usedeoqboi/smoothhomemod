package dev.smoothhome.mixin;

import dev.smoothhome.HomeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public class GuiMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen smoothhome$replaceTitle(Screen screen) {
        if (screen instanceof TitleScreen || (screen == null && Minecraft.getInstance().level == null)) {
            return new HomeScreen();
        }
        return screen;
    }
}
