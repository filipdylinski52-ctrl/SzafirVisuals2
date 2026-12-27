package pl.szafir;

import net.minecraft.client.gui.DrawContext;

// płynne przejścia, niezależne od FPS
public class Anim {
    public float value;
    private long last;

    public float to(float target, float speed) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : Math.min((now - last) / 1e9f, 0.05f);
        last = now;
        value += (target - value) * (1 - (float) Math.exp(-speed * dt));
        return value;
    }

    // prostokąt z zaokrąglonymi rogami
    public static void round(DrawContext ctx, int x1, int y1, int x2, int y2, int c) {
        c = Szafir.sat(c);
        ctx.fill(x1 + 2, y1, x2 - 2, y1 + 1, c);
        ctx.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, c);
        ctx.fill(x1, y1 + 2, x2, y2 - 2, c);
        ctx.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, c);
        ctx.fill(x1 + 2, y2 - 1, x2 - 2, y2, c);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = a >>> s & 255, cb = b >>> s & 255;
            out |= Math.round(ca + (cb - ca) * t) << s;
        }
        return out;
    }
}
