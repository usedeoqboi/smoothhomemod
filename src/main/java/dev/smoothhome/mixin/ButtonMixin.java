package dev.smoothhome.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public class ButtonMixin {
    // require = 0: if the method name differs, buttons stay vanilla instead of crashing
    @Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true, require = 0)
    private void smoothhome$card(GuiGraphicsExtractor g, CallbackInfo ci) {
        if (Minecraft.getInstance().level != null) return;
        AbstractButton b = (AbstractButton) (Object) this;
        int x = b.getX(), y = b.getY(), r = x + b.getWidth(), bottom = y + b.getHeight();
        boolean hot = b.active && b.isHoveredOrFocused();
        g.fill(x, y, r, bottom, hot ? 0xF02E3358 : b.active ? 0xE6161B33 : 0x99101322);
        g.fill(x, bottom - 2, r, bottom, hot ? 0xFFC084FC : b.active ? 0xFF60A5FA : 0xFF3A3F55);
        ci.cancel();
    }
}
