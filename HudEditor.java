package pl.szafir;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private final Config c = Szafir.cfg;
    private boolean drag;
    private double offX, offY;

    public HudEditor() { super(Text.literal("Pasek gracza")); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        // bez rozmycia, żeby było widać grę
        ctx.drawCenteredTextWithShadow(textRenderer, "Przeciągnij pasek. Kółko myszy: rozmiar (" + c.hudScale
                + "%). R: reset. ESC: zapisz", width / 2, 12, 0xFF2EE6C9);
        TargetHud.drawAt(ctx, client, client.player, 1);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        double x = width / 2.0 + c.hudX, y = height / 2.0 + c.hudY, s = c.hudScale / 100.0;
        drag = mx >= x && mx < x + 164 * s && my >= y && my < y + 74 * s;
        offX = mx - x;
        offY = my - y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag) {
            c.hudX = (int) (mx - offX - width / 2.0);
            c.hudY = (int) (my - offY - height / 2.0);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        c.hudScale = Math.max(50, Math.min(200, c.hudScale + (int) Math.signum(vertical) * 5));
        return true;
    }

    @Override
    public boolean keyPressed(int code, int scan, int mods) {
        if (code == org.lwjgl.glfw.GLFW.GLFW_KEY_R) {
            c.hudX = 20; c.hudY = 10; c.hudScale = 100;
            return true;
        }
        return super.keyPressed(code, scan, mods);
    }

    @Override public void removed() { c.save(); }
    @Override public boolean shouldPause() { return false; }
}
