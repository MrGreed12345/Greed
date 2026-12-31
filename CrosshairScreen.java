package greed;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public class CrosshairScreen extends Screen {
    private final Screen parent;
    public CrosshairScreen(Screen p) { super(Component.literal("Crosshair")); parent = p; }
    protected void init() {
        int x = width/2 + 100;
        addRenderableWidget(new GoldWidget(x, 40, 70, Config.c.customCross ? "Custom: ON" : "Custom: OFF", () -> { Config.c.customCross = !Config.c.customCross; rebuildWidgets(); }));
        addRenderableWidget(new GoldWidget(x, 64, 70, "Color", () -> minecraft.setScreen(new SettingsScreen(this, "Crosshair"))));
        addRenderableWidget(new GoldWidget(x, 88, 70, "Clear", () -> Config.c.cross = "0".repeat(225)));
        addRenderableWidget(new GoldWidget(x, 112, 70, "Done", this::onClose));
    }
    private boolean paint(MouseButtonEvent e) {
        int col = (int)Math.floor((e.x() - width/2 + 90) / 12), row = (int)Math.floor((e.y() - 30) / 12);
        if (col < 0 || col > 14 || row < 0 || row > 14) return false;
        char[] p = Config.c.cross.toCharArray();
        p[row * 15 + col] = e.button() == 1 ? '0' : '1';
        Config.c.cross = new String(p);
        Config.c.customCross = true;
        return true;
    }
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return super.mouseClicked(e, dbl) || paint(e); }
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) { return paint(e); }
    public static void cross(GuiGraphics g, int cx, int cy, int s) {
        for (int i = 0; i < 225; i++) if (Config.c.cross.charAt(i) == '1') {
            int x = cx + (i % 15 - 7) * s, y = cy + (i / 15 - 7) * s;
            g.fill(x, y, x + s, y + s, 0xFF000000 | Config.c.crossRGB);
        }
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        g.fill(0, 0, width, height, 0xEE07060A);
        for (int r = 0; r < 15; r++) for (int c = 0; c < 15; c++)
            g.fill(width/2 - 90 + c*12, 30 + r*12, width/2 - 90 + c*12 + 11, 30 + r*12 + 11, 0xFF1C1810);
        cross(g, width/2 - 6, 114, 12);
        g.drawCenteredString(font, "Left click: draw   Right click: erase", width/2, 16, 0xFFFFE6A0);
    }
    public void onClose() { Config.save(); minecraft.setScreen(parent); }
}
