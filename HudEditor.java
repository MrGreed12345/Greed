package greed;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public class HudEditor extends Screen {
    private final Screen parent;
    private int drag = -1, grabX, grabY;
    public HudEditor(Screen p) { super(Component.literal("HUD Editor")); parent = p; }
    private int[] box(int i, List<String> lines) {
        Config c = Config.c;
        if (i == 4) return new int[]{width/2 - 91 + c.hotbarX, height - 22 + c.hotbarY, 182, 22};
        if (i == 5) return new int[]{width - 52 + c.effectsX, 1 + c.effectsY, 50, 50};
        return Hud.bounds(i, width, height, lines);
    }
    private int at(double x, double y) {
        List<String> lines = Hud.lines(true);
        for (int i = 5; i >= 0; i--) {
            int[] b = box(i, lines);
            if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) return i;
        }
        return -1;
    }
    protected void init() {
        addRenderableWidget(new GoldWidget(width/2 - 50, height/2 + 20, 100, "Reset layout", () -> {
            Config c = Config.c, d = new Config();
            c.hotbarX = c.hotbarY = c.effectsX = c.effectsY = 0;
            c.infoS = c.keysS = c.armorS = c.invS = 1; c.invX = d.invX; c.invY = d.invY;
            c.infoX = d.infoX; c.infoY = d.infoY; c.keysX = d.keysX; c.keysY = d.keysY; c.armorX = d.armorX; c.armorY = d.armorY;
        }));
        addRenderableWidget(new GoldWidget(width/2 - 50, height/2 + 40, 100, "Done", this::onClose));
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        g.fill(0, 0, width, height, minecraft.level == null ? 0xFF121215 : 0x66000000);
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        List<String> lines = Hud.lines(true);
        int over = drag >= 0 ? drag : at(mx, my);
        for (int i = 0; i < 6; i++) {
            int[] b = box(i, lines);
            if (i < 4) Hud.draw(g, i, lines, true);
            else { g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], 0x60000000); g.drawString(font, i == 4 ? "Hotbar" : "Effects", b[0] + 4, b[1] + 6, 0xFFFFFFFF); }
            if (i < 4 && !Hud.shown(i)) { g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], 0xB0000000); g.drawString(font, "off", b[0] + 2, b[1] + 2, 0xFFFF7070); }
            int edge = i == over ? 0xFFD9AA35 : 0x50FFFFFF;
            g.fill(b[0], b[1], b[0] + b[2], b[1] + 1, edge); g.fill(b[0], b[1] + b[3] - 1, b[0] + b[2], b[1] + b[3], edge);
            g.fill(b[0], b[1], b[0] + 1, b[1] + b[3], edge); g.fill(b[0] + b[2] - 1, b[1], b[0] + b[2], b[1] + b[3], edge);
        }
        if (drag >= 0) {
            int[] b = box(drag, lines);
            if (Math.abs(b[0] + b[2]/2 - width/2) <= 1) g.fill(width/2, 0, width/2 + 1, height, 0x80D9AA35);
            if (Math.abs(b[1] + b[3]/2 - height/2) <= 1) g.fill(0, height/2, width, height/2 + 1, 0x80D9AA35);
        }
        g.drawCenteredString(font, "Drag to move. Scroll to resize. Right click to hide.", width/2, height/2 - 14, 0xFFFFFFFF);
        if (over >= 0) {
            int[] b = box(over, lines);
            String info = (over < 4 ? Hud.NAMES[over] + "  " + Math.round(Hud.scale(over) * 100) + "%" : over == 4 ? "Hotbar" : "Effects") + "  x " + b[0] + "  y " + b[1];
            g.drawCenteredString(font, info, width/2, height/2, 0xFFD9AA35);
        }
    }
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (super.mouseClicked(e, dbl)) return true;
        int i = at(e.x(), e.y());
        if (i < 0) return false;
        if (e.button() == 1) { if (i < 4) Hud.toggle(i); return true; }
        int[] b = box(i, Hud.lines(true));
        drag = i; grabX = (int)e.x() - b[0]; grabY = (int)e.y() - b[1];
        return true;
    }
    private static int snap(int v, int size, int screen) {
        if (Math.abs(v) < 5) return 0;
        if (Math.abs(v + size - screen) < 5) return screen - size;
        if (Math.abs(v + size/2 - screen/2) < 5) return screen/2 - size/2;
        return Math.max(0, Math.min(screen - size, v));
    }
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (drag < 0) return false;
        int[] b = box(drag, Hud.lines(true));
        int x = snap((int)e.x() - grabX, b[2], width), y = snap((int)e.y() - grabY, b[3], height);
        Config c = Config.c;
        if (drag == 4) { c.hotbarX += x - b[0]; c.hotbarY += y - b[1]; }
        else if (drag == 5) { c.effectsX += x - b[0]; c.effectsY += y - b[1]; }
        else Hud.move(drag, x, y);
        return true;
    }
    public boolean mouseReleased(MouseButtonEvent e) { drag = -1; return super.mouseReleased(e); }
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        int i = at(x, y);
        if (i >= 0 && i < 4) Hud.setScale(i, Hud.scale(i) + 0.1f * (float)Math.signum(sy));
        return true;
    }
    public void onClose() { Config.save(); minecraft.setScreen(parent); }
}
