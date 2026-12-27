package pl.szafir;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

public class TargetHud {
    private static final double RANGE = 20;

    private static final Anim show = new Anim(), health = new Anim();
    private static AbstractClientPlayerEntity last;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Szafir.cfg.enabled || !Szafir.cfg.targetHud || mc.options.hudHidden) return;
        AbstractClientPlayerEntity p = findTarget(mc);
        if (p != null) {
            if (p != last) health.value = p.getHealth();
            last = p;
        }
        float a = show.to(p != null ? 1 : 0, 14);
        if (last == null || mc.world == null || a < 0.02f) { if (p == null && a < 0.02f) last = null; return; }

        drawAt(ctx, mc, last, a);
    }

    static void drawAt(DrawContext ctx, MinecraftClient mc, AbstractClientPlayerEntity p, float anim) {
        float scale = Szafir.cfg.hudScale / 100f * anim;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(ctx.getScaledWindowWidth() / 2f + Szafir.cfg.hudX,
                ctx.getScaledWindowHeight() / 2f + Szafir.cfg.hudY, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        draw(ctx, mc, p);
        ctx.getMatrices().pop();
    }

    // gracz, na którego patrzysz (albo null)
    static AbstractClientPlayerEntity findTarget(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return null;
        Entity cam = mc.getCameraEntity();
        if (cam == null) return null;
        Vec3d start = cam.getCameraPosVec(1f);
        Vec3d look = cam.getRotationVec(1f).multiply(RANGE);
        EntityHitResult hit = ProjectileUtil.raycast(cam, start, start.add(look),
                cam.getBoundingBox().stretch(look).expand(1),
                e -> e != mc.player && e instanceof AbstractClientPlayerEntity && !e.isSpectator() && !e.isInvisible(),
                RANGE * RANGE);
        if (hit == null || !mc.player.canSee(hit.getEntity())) return null;
        return (AbstractClientPlayerEntity) hit.getEntity();
    }

    private static void draw(DrawContext ctx, MinecraftClient mc, AbstractClientPlayerEntity p) {
        int x = 0, y = 0;
        Anim.round(ctx, x - 1, y - 1, x + 165, y + 75, 0xFF20B2AA);
        Anim.round(ctx, x, y, x + 164, y + 74, 0xF0062A2E);
        PlayerSkinDrawer.draw(ctx, p.getSkinTextures(), x + 6, y + 6, 32);
        ctx.drawTextWithShadow(mc.textRenderer, p.getName(), x + 44, y + 7, Szafir.sat(0xFF2EE6C9));
        ctx.drawTextWithShadow(mc.textRenderer, String.format("HP: %.1f", p.getHealth()), x + 44, y + 19, 0xFFFFFFFF);
        float hp = health.to(p.getHealth(), 9);
        int bar = Math.round(112 * Math.max(0, Math.min(1, hp / p.getMaxHealth())));
        ctx.fill(x + 44, y + 31, x + 156, y + 36, 0xFF0E4F55);
        ctx.fill(x + 44, y + 31, x + 44 + bar, y + 36, Szafir.sat(0xFF2EE6C9));

        // hełm, klata, spodnie, buty, pierwsza ręka, druga ręka
        ItemStack[] items = {
                p.getEquippedStack(EquipmentSlot.HEAD), p.getEquippedStack(EquipmentSlot.CHEST),
                p.getEquippedStack(EquipmentSlot.LEGS), p.getEquippedStack(EquipmentSlot.FEET),
                p.getMainHandStack(), p.getOffHandStack()};
        for (int i = 0; i < items.length; i++) {
            ItemStack s = items[i];
            int ix = x + 8 + i * 26, iy = y + 44;
            ctx.fill(ix - 1, iy - 1, ix + 17, iy + 17, i < 4 ? 0xFF0E4F55 : 0xFF17706C);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, ix, iy);
            ctx.drawStackOverlay(mc.textRenderer, s, ix, iy);
            if (s.isDamageable()) {
                int pct = (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage();
                ctx.drawCenteredTextWithShadow(mc.textRenderer, pct + "%", ix + 8, iy + 19,
                        pct > 50 ? 0xFF7FFFD4 : pct > 20 ? 0xFFFFD040 : 0xFFFF4060);
            }
        }
    }
}
