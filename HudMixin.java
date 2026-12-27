package pl.szafir.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.szafir.Szafir;

@Mixin(InGameHud.class)
public class HudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void szafir$crosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        if (!Szafir.cfg.enabled || !Szafir.cfg.crosshair) return;
        if (!MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        Szafir.drawCrosshair(ctx, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2);
        ci.cancel();
    }
}
