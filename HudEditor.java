package greed;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public class HudEditor extends Screen {
    private final Screen parent;
    private int drag = -1; private double lastX, lastY;
    public HudEditor(Screen p) { super(Component.literal("HUD Editor")); parent = p; }
    private int[][] boxes() {
        Config c = Config.c;
        return new int[][]{ {width/2 - 91 + c.hotbarX, height - 22 + c.hotbarY, 182, 22},
            {width - 52 + c.effectsX, 1 + c.effectsY, 50, 50}, {c.infoX, c.infoY, 110, 26}, {c.keysX, c.keysY, 64, 56}, {c.armorX, c.armorY, 36, 72} };
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) { g.fill(0, 0, width, height, 0x55000000); }
    public void render(GuiGraphics g, int mx, int my, float d) {
        String[] n = {"Hotbar", "Effects", "Info", "Keys", "Armor"};
        int[][] b = boxes();
        for (int i = 0; i < 5; i++) {
            g.fill(b[i][0], b[i][1], b[i][0]+b[i][2], b[i][1]+b[i][3], 0x99000000 | (Config.accentColor() & 0xFFFFFF));
            g.drawString(font, n[i], b[i][0]+4, b[i][1]+6, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, "Drag the boxes. ESC saves.", width/2, height/2, 0xFFFFFFFF);
    }
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        int[][] b = boxes();
        for (int i = 0; i < 5; i++)
            if (e.x() >= b[i][0] && e.x() < b[i][0]+b[i][2] && e.y() >= b[i][1] && e.y() < b[i][1]+b[i][3]) { drag = i; lastX = e.x(); lastY = e.y(); return true; }
        return false;
    }
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (drag < 0) return false;
        int x = (int)(e.x() - lastX), y = (int)(e.y() - lastY);
        lastX += x; lastY += y;
        Config c = Config.c;
        if (drag == 0) { c.hotbarX += x; c.hotbarY += y; }
        if (drag == 1) { c.effectsX += x; c.effectsY += y; }
        if (drag == 2) { c.infoX += x; c.infoY += y; }
        if (drag == 4) { c.armorX += x; c.armorY += y; }
        if (drag == 3) { c.keysX += x; c.keysY += y; }
        return true;
    }
    public boolean mouseReleased(MouseButtonEvent e) { drag = -1; return true; }
    public void onClose() { Config.save(); minecraft.setScreen(parent); }
}
