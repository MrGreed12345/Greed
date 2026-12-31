package greed;
import java.util.function.DoubleConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public class GoldWidget extends AbstractWidget {
    private final Runnable run;
    public boolean lit;
    private String name;
    private double min, max, value;
    private float hover;
    private DoubleConsumer set;
    public GoldWidget(int x, int y, int w, String label, Runnable run) { super(x, y, w, 20, Component.literal(label)); this.run = run; }
    public GoldWidget(int x, int y, int w, String name, double min, double max, double now, DoubleConsumer set) {
        this(x, y, w, "", (Runnable)null);
        this.name = name; this.min = min; this.max = max; this.set = set; this.value = (now - min) / (max - min); label();
    }
    public static void round(GuiGraphics g, int x, int y, int w, int h, int top, int bottom) {
        g.fill(x + 2, y, x + w - 2, y + 1, top);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, top);
        g.fillGradient(x, y + 2, x + w, y + h - 2, top, bottom);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, bottom);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, bottom);
    }
    private void label() { setMessage(Component.literal(name + " " + Math.round((min + value * (max - min)) * 100) + "%")); }
    private void move(double mx) {
        value = Math.max(0, Math.min(1, (mx - getX()) / getWidth()));
        set.accept(min + value * (max - min)); label();
    }
    public void onClick(MouseButtonEvent e, boolean dbl) { if (set != null) move(e.x()); else run.run(); }
    public void onDrag(MouseButtonEvent e, double dx, double dy) { if (set != null) move(e.x()); }
    protected void renderWidget(GuiGraphics g, int mx, int my, float d) {
        hover += ((isHoveredOrFocused() ? 1 : 0) - hover) * 0.25f;
        int x = getX(), y = getY() + 2, w = getWidth();
        String t = getMessage().getString();
        boolean heart = t.equals("♥"), over = isHoveredOrFocused();
        int bg = t.equals("Enabled") ? 0xF0D9AA35 : lit && !heart ? 0xF0F2F2F4 : 0x9A2C2C32;
        int text = heart ? (lit ? 0xFFFF5C6C : 0xFF8B8B93) : lit ? 0xFF17171B : 0xFFFFFFFF;
        round(g, x, y, w, 16, bg, bg);
        if (hover > 0.02f) round(g, x, y, w, 16, (int)(hover * 50) << 24 | 0xFFFFFF, (int)(hover * 50) << 24 | 0xFFFFFF);
        if (set != null) g.fill(x + 2, y + 14, x + 2 + (int)((w - 4) * value), y + 15, 0xFFFFFFFF);
        var font = Minecraft.getInstance().font;
        g.drawString(font, getMessage(), x + (w - font.width(getMessage())) / 2, y + 4, text, false);
        if (over) g.fill(x + 3, y + 15, x + w - 3, y + 16, 0x60FFFFFF);
    }
    protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
}
