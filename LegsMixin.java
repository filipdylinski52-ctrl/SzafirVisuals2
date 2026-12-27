package pl.szafir.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.szafir.Szafir;

@Mixin(BipedEntityModel.class)
public class LegsMixin {
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At("TAIL"))
    private void szafir$legs(BipedEntityRenderState state, CallbackInfo ci) {
        if (!Szafir.cfg.enabled || Szafir.cfg.legs == 0 || !(state instanceof PlayerEntityRenderState s)) return;
        var me = MinecraftClient.getInstance().player;
        if (Szafir.cfg.legs == 1 && (me == null || s.id != me.getId())) return;
        if (rightLeg.pitch < -1.2f && leftLeg.pitch < -1.2f) return; // siedzi
        rightLeg.pitch = 0;
        leftLeg.pitch = 0;
    }
}
