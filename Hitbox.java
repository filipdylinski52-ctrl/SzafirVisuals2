package pl.szafir;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Hitbox {
    // zwykłe linie: ściany je zasłaniają, tak jak przy F3+B
    static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Szafir.cfg.enabled || Szafir.cfg.hitbox == 0 || mc.world == null || ctx.consumers() == null) return;
        int c = Szafir.sat(Szafir.COLORS[Szafir.cfg.hitbox - 1]);
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        float delta = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e.isInvisible()
                    || e == mc.player && mc.options.getPerspective().isFirstPerson()) continue;
            Box box = e.getBoundingBox()
                    .offset(e.getLerpedPos(delta).subtract(e.getPos()))
                    .offset(-cam.x, -cam.y, -cam.z).expand(0.003);
            VertexRendering.drawBox(ctx.matrixStack(), lines, box, r, g, b, 1f);
        }
    }
}
