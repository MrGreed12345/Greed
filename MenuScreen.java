package greed;
import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public class MenuScreen extends Screen {
    private final Screen parent;
    public MenuScreen(Screen parent) { super(Component.literal("Greed Settings")); this.parent = parent; }
    private void slider(int row, String name, double min, double max, double now, DoubleConsumer set) {
        addRenderableWidget(new AbstractSliderButton(width/2 - 100, 50 + row*24, 200, 20, Component.empty(), (now-min)/(max-min)) {
            { updateMessage(); }
            protected void updateMessage() { setMessage(Component.literal(name + ": " + Math.round((min + value*(max-min))*100) + "%")); }
            protected void applyValue() { set.accept(min + value*(max-min)); }
        });
    }
    private void button(int row, String label, Runnable r) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> { r.run(); rebuildWidgets(); }).bounds(width/2 - 100, 50 + row*24, 200, 20).build());
    }
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("FPS Boost"), b -> { Boost.apply(); b.setMessage(Component.literal("Boost applied")); }).bounds(4, 4, 90, 20).build());
        Config c = Config.c;
        slider(0, "FOV", 0.5, 1.5, c.fov, v -> c.fov = v);
        slider(1, "Fog distance", 0.1, 3, c.fog, v -> c.fog = v);
        button(2, "Sky: " + Config.SKY_NAMES[Math.floorMod(c.sky, 7)], () -> c.sky = (c.sky + 1) % 7);
        button(3, "Change accent color", () -> c.accent++);
        button(4, "Info panel: " + (c.info ? "ON" : "OFF"), () -> c.info = !c.info);
        button(5, "Edit HUD layout", () -> minecraft.setScreen(new HudEditor(this)));
        button(6, "Reset all", () -> { Config.c = new Config(); Config.save(); minecraft.setScreen(new MenuScreen(parent)); });
        button(7, "Done", this::onClose);
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        g.fill(0, 0, width, height, minecraft.level == null ? 0xFF07070B : 0x66000000);
        g.fill(width/2 - 112, 22, width/2 + 112, 246, 0xDD0B0B10);
        g.fill(width/2 - 112, 22, width/2 + 112, 24, Config.accentColor());
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        Logo.draw(g, width/2, 29, 3);
    }
    public void onClose() { Config.save(); minecraft.setScreen(parent); }
}
