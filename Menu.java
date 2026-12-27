package pl.szafir;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.*;

public class Menu extends Screen {
    private record Row(Supplier<String> label, IntConsumer change) {}
    private final List<Row> rows = new ArrayList<>();
    private final Config c = Szafir.cfg;

    private boolean confirm;
    // dwa przyciski w prawej kolumnie
    private final List<Row> side = new ArrayList<>();
    private final Anim open = new Anim();
    private final Anim[] hovers = new Anim[20];

    public Menu() {
        super(Text.literal("Szafir Visuals"));
        String[] kill = {"Wywrotka", "Spirala", "Wybuch", "Piorun"};
        String[] sounds = {"Dzwonek", "Kryształ", "Pop", "Własny (hit.wav)"};
        String[] styles = {"Plus", "Kropka", "Kółko", "Rysowany"};
        String[] colors = {"Morski", "Turkus", "Ciemny turkus", "Akwamaryn", "Biały", "Czerwony"};
        add(() -> "Visuals: " + on(c.enabled), d -> c.enabled = !c.enabled);
        add(() -> "Kill effect: " + on(c.killEffect), d -> c.killEffect = !c.killEffect);
        add(() -> "Styl killa: " + kill[c.killStyle], d -> c.killStyle = wrap(c.killStyle + d, 0, 3));
        add(() -> "Dźwięk: " + sounds[c.sound], d -> { c.sound = wrap(c.sound + d, 0, 3); Szafir.playHit(); });
        add(() -> "Głośność: " + c.volume + "%", d -> { c.volume = wrap(c.volume + d * 10, 0, 100); Szafir.playHit(); });
        add(() -> "Celownik: " + on(c.crosshair), d -> c.crosshair = !c.crosshair);
        add(() -> "Kształt: " + styles[c.style], d -> c.style = wrap(c.style + d, 0, 3));
        add(() -> "Rozmiar: " + c.size, d -> c.size = wrap(c.size + d, 1, 12));
        add(() -> "Przerwa: " + c.gap, d -> c.gap = wrap(c.gap + d, 0, 8));
        add(() -> "Grubość: " + c.thick, d -> c.thick = wrap(c.thick + d, 1, 4));
        add(() -> "Kolor: " + colors[c.color], d -> c.color = wrap(c.color + d, 0, 5));
        add(() -> "Target HUD: " + on(c.targetHud), d -> c.targetHud = !c.targetHud);
        add(() -> "Cząsteczki: " + on(c.targetParticles), d -> c.targetParticles = !c.targetParticles);
        add(() -> "Ustaw pasek gracza...", d -> client.setScreen(new HudEditor()));
        add(() -> "Nasycenie: " + c.saturation + "%", d -> c.saturation = wrap(c.saturation + d * 10, 0, 150));
        add(() -> confirm ? "Na pewno? Kliknij jeszcze raz" : "Zresetuj ustawienia", d -> {
            if (!confirm) { confirm = true; return; }
            Szafir.cfg = new Config();
            Szafir.cfg.save();
            client.setScreen(new Menu());
        });
        String[] legs = {"Ruszają się", "Moje stoją", "Wszyscy stoją"};
        side.add(new Row(() -> "China hat: " + on(c.chinaHat), d -> c.chinaHat = !c.chinaHat));
        side.add(new Row(() -> legs[c.legs], d -> c.legs = wrap(c.legs + d, 0, 2)));
        String[] boxes = {"WYŁ", "Morski", "Turkus", "Ciemny", "Akwamaryn", "Biały", "Czerwony"};
        side.add(new Row(() -> "Hitbox: " + boxes[c.hitbox], d -> c.hitbox = wrap(c.hitbox + d, 0, 6)));
    }

    private void add(Supplier<String> l, IntConsumer a) { rows.add(new Row(l, a)); }
    private static String on(boolean b) { return b ? "WŁ" : "WYŁ"; }
    private static int wrap(int v, int min, int max) { return v > max ? min : v < min ? max : v; }
    private int left() { return width / 2 - 145; }
    private int top() { return height / 2 - 120; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = left(), y = top();
        float s = 0.85f + 0.15f * open.to(1, 16);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f, 0);
        ctx.getMatrices().scale(s, s, 1);
        ctx.getMatrices().translate(-width / 2f, -height / 2f, 0);
        Anim.round(ctx, x - 1, y - 1, x + 291, y + 241, 0xFF20B2AA);
        Anim.round(ctx, x, y, x + 290, y + 240, 0xF0062A2E);
        ctx.drawTextWithShadow(textRenderer, "◆ SZAFIR VISUALS", x + 8, y + 8, Szafir.sat(0xFF2EE6C9));
        for (int i = 0; i < rows.size(); i++) {
            int ry = y + 24 + i * 13;
            boolean hover = mx >= x + 8 && mx < x + 168 && my >= ry && my < ry + 12;
            if (hovers[i] == null) hovers[i] = new Anim();
            float h = hovers[i].to(hover ? 1 : 0, 18);
            Anim.round(ctx, x + 8, ry, x + 168, ry + 12, Anim.mix(0xFF0E4F55, 0xFF178F89, h));
            ctx.drawTextWithShadow(textRenderer, rows.get(i).label().get(), x + 12 + Math.round(h * 4), ry + 2, 0xFFFFFFFF);
        }
        for (int i = 0; i < side.size(); i++) {
            int sy = y + 192 + i * 15;
            Anim.round(ctx, x + 180, sy, x + 280, sy + 13, 0xFF0E4F55);
            ctx.drawTextWithShadow(textRenderer, side.get(i).label().get(), x + 184, sy + 3, 0xFFFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, "Rysuj celownik:", x + 180, y + 24, 0xFF7FFFD4);
        for (int i = 0; i < 121; i++) {
            int px = x + 180 + i % 11 * 9, py = y + 36 + i / 11 * 9;
            ctx.fill(px, py, px + 8, py + 8, c.pixels.charAt(i) == '1' ? Szafir.sat(Szafir.COLORS[c.color]) : 0xFF0E4F55);
        }
        ctx.drawTextWithShadow(textRenderer, "Podgląd:", x + 180, y + 142, 0xFF7FFFD4);
        Szafir.drawCrosshair(ctx, x + 229, y + 172);
        ctx.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        int row = (int) Math.floor((my - y - 24) / 13);
        if (mx >= x + 8 && mx < x + 168 && row >= 0 && row < rows.size()) {
            rows.get(row).change().accept(button == 1 ? -1 : 1);
            return true;
        }
        int sr = (int) Math.floor((my - y - 192) / 15);
        if (mx >= x + 180 && mx < x + 280 && sr >= 0 && sr < side.size()) {
            side.get(sr).change().accept(button == 1 ? -1 : 1);
            return true;
        }
        int gx = (int) Math.floor((mx - x - 180) / 9), gy = (int) Math.floor((my - y - 36) / 9);
        if (gx >= 0 && gx < 11 && gy >= 0 && gy < 11) {
            StringBuilder p = new StringBuilder(c.pixels);
            p.setCharAt(gy * 11 + gx, button == 1 ? '0' : '1');
            c.pixels = p.toString();
            c.style = 3;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int code, int scan, int mods) {
        if (Szafir.key.matchesKey(code, scan)) { close(); return true; }
        return super.keyPressed(code, scan, mods);
    }

    @Override public void removed() { Szafir.cfg.save(); }
    @Override public boolean shouldPause() { return false; }
}
