package greed;
import java.util.function.DoubleConsumer;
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
    private DoubleConsumer set;
    public GoldWidget(int x, int y, int w, String label, Runnable run) { super(x, y, w, 20, Component.literal(label)); this.run = run; }
    public GoldWidget(int x, int y, int w, String name, double min, double max, double now, DoubleConsumer set) {
        this(x, y, w, "", null);
        this.name = name; this.min = min; this.max = max; this.set = set; this.value = (now - min) / (max - min); label();
    }
    private void label() { setMessage(Component.literal(name + ": " + Math.round((min + value * (max - min)) * 100) + "%")); }
    private void move(double mx) {
        value = Math.max(0, Math.min(1, (mx - getX()) / getWidth()));
        set.accept(min + value * (max - min)); label();
    }
    public void onClick(MouseButtonEvent e, boolean dbl) { if (set != null) move(e.x()); else run.run(); }
    public void onDrag(MouseButtonEvent e, double dx, double dy) { if (set != null) move(e.x()); }
    protected void renderWidget(GuiGraphics g, int mx, int my, float d) {
        Greed.box(g, getX(), getY(), getWidth(), 20, "", false);
        if (isHoveredOrFocused()) g.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + 19, 0x44FFC850);
        if (set != null) g.fill(getX() + 1, getY() + 17, getX() + 1 + (int)((getWidth() - 2) * value), getY() + 19, 0xFFFFC300);
        if (lit) g.fillGradient(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + 19, 0xFFE8C766, 0xFF9C7420);
        g.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, getMessage(), getX() + getWidth() / 2, getY() + 6, lit ? 0xFF1A1204 : 0xFFFFE6A0);
    }
    protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
}
