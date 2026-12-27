package pl.szafir;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.*;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import javax.sound.sampled.*;
import java.io.File;
import java.util.*;

public class Szafir implements ClientModInitializer {
    public static final int[] COLORS = {0xFF20B2AA, 0xFF2EE6C9, 0xFF00CED1, 0xFF7FFFD4, 0xFFFFFFFF, 0xFFFF4060};
    public static Config cfg;
    public static KeyBinding key;
    // ostatnio zaatakowane cele -> ile ticków jeszcze je śledzić
    private final Map<LivingEntity, Integer> targets = new HashMap<>();

    @Override
    public void onInitializeClient() {
        cfg = Config.load();
        cfg.save();
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu Szafir", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, "Szafir Visuals"));

        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register(
                (ctx, tick) -> TargetHud.render(ctx));

        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(ChinaHat::render);
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Hitbox::render);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && cfg.enabled && !player.isSpectator()
                    && entity instanceof LivingEntity living && living.isAlive()) {
                targets.put(living, 100);
                playHit();
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new Menu());
            if (mc.world == null) { targets.clear(); return; }
            if (cfg.enabled && cfg.targetParticles) orbit(mc);
            Corpse.tick(mc.world);
            var it = targets.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                LivingEntity t = e.getKey();
                if (t.isDead() || t.deathTime > 0 || t.getRemovalReason() == Entity.RemovalReason.KILLED) {
                    if (cfg.enabled && cfg.killEffect) killEffect(mc.world, t);
                    it.remove();
                } else if (t.isRemoved() || e.getValue() <= 0) it.remove();
                else e.setValue(e.getValue() - 1);
            }
        });
    }

    private static void orbit(MinecraftClient mc) {
        var p = TargetHud.findTarget(mc);
        if (p == null) return;
        var dust = new DustParticleEffect(sat(COLORS[cfg.color]) & 0xFFFFFF, 0.5f);
        for (int step = 0; step < 8; step++) { // 2 smugi, po 4 punkty na tick
            int i = step % 2;
            double time = (mc.world.getTime() + (step / 2) / 4.0) * 0.3;
            double a = time + i * Math.PI;
            double h = p.getHeight() / 2 + Math.sin(time * 0.4 + i * Math.PI) * p.getHeight() / 2;
            mc.particleManager.addParticle(dust, p.getX() + Math.cos(a) * 0.8, p.getY() + h,
                    p.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
        }
    }

    // kolor po zmianie nasycenia (0% = szary, 100% = oryginał, 150% = mocniejszy)
    public static int sat(int argb) {
        float[] hsb = java.awt.Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
        float s = Math.min(1f, hsb[1] * cfg.saturation / 100f);
        return argb & 0xFF000000 | java.awt.Color.HSBtoRGB(hsb[0], s, hsb[2]) & 0xFFFFFF;
    }

    public static void playHit() {
        if (cfg.sound == 3) { playFile(); return; }
        SoundEvent s = switch (cfg.sound) {
            case 1 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
            case 2 -> SoundEvents.ENTITY_CHICKEN_EGG;
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(s, 1.4f, cfg.volume / 100f));
    }

    private static void playFile() {
        File f = Config.DIR.resolve("hit.wav").toFile();
        if (!f.exists() || cfg.volume == 0) return;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                ((FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN))
                        .setValue((float) (20 * Math.log10(cfg.volume / 100.0)));
            }
            clip.addLineListener(ev -> { if (ev.getType() == LineEvent.Type.STOP) clip.close(); });
            clip.start();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void killEffect(ClientWorld w, LivingEntity t) {
        double x = t.getX(), y = t.getY(), z = t.getZ();
        var dust = new DustParticleEffect(sat(COLORS[cfg.color]) & 0xFFFFFF, 1.5f);
        if (cfg.killStyle == 0) {            // wywrotka
            if (t instanceof net.minecraft.client.network.AbstractClientPlayerEntity p) Corpse.spawn(w, p);
        } else if (cfg.killStyle == 1) {     // spirala
            for (int i = 0; i < 120; i++) {
                double a = i * 0.3;
                MinecraftClient.getInstance().particleManager.addParticle(dust, x + Math.cos(a), y + i * 0.025, z + Math.sin(a), 0, 0, 0);
            }
        } else if (cfg.killStyle == 2) {     // wybuch
            var r = w.random;
            for (int i = 0; i < 80; i++) {
                MinecraftClient.getInstance().particleManager.addParticle(dust, x + r.nextGaussian() * .6, y + 1 + r.nextGaussian() * .6,
                        z + r.nextGaussian() * .6, 0, 0, 0);
                MinecraftClient.getInstance().particleManager.addParticle(ParticleTypes.END_ROD, x, y + 1, z,
                        r.nextGaussian() * .15, r.nextGaussian() * .15, r.nextGaussian() * .15);
            }
        } else {                             // piorun (tylko wizualny)
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, w);
            bolt.setPosition(x, y, z);
            bolt.setCosmetic(true);
            w.addEntity(bolt);
        }
    }

    public static void drawCrosshair(DrawContext ctx, int cx, int cy) {
        int c = sat(COLORS[cfg.color]), s = cfg.size, g = cfg.gap, t = cfg.thick, h = t / 2;
        switch (cfg.style) {
            case 0 -> { // plus
                ctx.fill(cx - g - s, cy - h, cx - g, cy - h + t, c);
                ctx.fill(cx + g + 1, cy - h, cx + g + 1 + s, cy - h + t, c);
                ctx.fill(cx - h, cy - g - s, cx - h + t, cy - g, c);
                ctx.fill(cx - h, cy + g + 1, cx - h + t, cy + g + 1 + s, c);
            }
            case 1 -> ctx.fill(cx - h, cy - h, cx - h + t + 1, cy - h + t + 1, c); // kropka
            case 2 -> { // kółko
                for (int a = 0; a < 360; a += 6) {
                    int px = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * s);
                    int py = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * s);
                    ctx.fill(px, py, px + t, py + t, c);
                }
            }
            default -> { // własny, rysowany w menu
                for (int i = 0; i < 121; i++) {
                    if (cfg.pixels.charAt(i) != '1') continue;
                    int px = cx + i % 11 - 5, py = cy + i / 11 - 5;
                    ctx.fill(px, py, px + 1, py + 1, c);
                }
            }
        }
    }
}
