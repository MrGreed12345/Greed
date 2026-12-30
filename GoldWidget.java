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
        boolean heart = getMessage().getString().equals("♥");
        int text = lit ? 0xFF1C1403 : set != null ? 0xFFFFE6A0 : 0xFFA9A6B0;
        if (heart) text = lit ? 0xFFFFC93C : 0xFF77747F;
        round(g, x, y, w, 16, lit && !heart ? 0xFFEBCB6E : 0xFF4A4752, lit && !heart ? 0xFF8F6A1C : 0xFF34323A);
        round(g, x + 1, y + 1, w - 2, 14, lit && !heart ? 0xFFE3C060 : 0xFF2A2930, lit && !heart ? 0xFFB08A2E : 0xFF222128);
        if (set != null) g.fill(x + 3, y + 13, x + 3 + (int)((w - 6) * value), y + 15, 0xFFE3B93C);
        if (hover > 0.02f) g.fill(x + 1, y + 1, x + w - 1, y + 15, (int)(hover * 45) << 24 | 0xFFE9A8);
        g.drawString(Minecraft.getInstance().font, getMessage(), x + (w - Minecraft.getInstance().font.width(getMessage())) / 2, y + 4, text, false);
    }
    protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
}
