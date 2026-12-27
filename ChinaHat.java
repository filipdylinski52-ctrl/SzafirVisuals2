package pl.szafir;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class ChinaHat {
    // widoczny na twojej postaci w widoku z trzeciej osoby (F5)
    static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (!Szafir.cfg.enabled || !Szafir.cfg.chinaHat || p == null || p.isInvisible() || p.isSpectator()
                || mc.options.getPerspective().isFirstPerson() || ctx.consumers() == null) return;
        Vec3d pos = p.getLerpedPos(ctx.tickCounter().getTickDelta(false))
                .subtract(ctx.camera().getPos());
        Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
        VertexConsumer v = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        float x = (float) pos.x, z = (float) pos.z, y = (float) pos.y + p.getHeight() + 0.02f;
        for (int i = 0; i < 36; i++) {
            double a = Math.toRadians(i * 10), b = Math.toRadians((i + 1) * 10);
            int color = i % 2 == 0 ? 0xC0FF2020 : 0xC0D81818;
            v.vertex(m, x, y + 0.32f, z).color(color);
            v.vertex(m, x, y + 0.32f, z).color(color);
            v.vertex(m, x + (float) Math.cos(a) * 0.6f, y, z + (float) Math.sin(a) * 0.6f).color(color);
            v.vertex(m, x + (float) Math.cos(b) * 0.6f, y, z + (float) Math.sin(b) * 0.6f).color(color);
        }
    }
}
