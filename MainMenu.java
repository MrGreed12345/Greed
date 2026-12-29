package greed;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
public class MainMenu extends Screen {
    public MainMenu() { super(Component.literal("Greed")); }
    private void add(String t, int i, Runnable r) {
        addRenderableWidget(Button.builder(Component.literal(t), b -> r.run()).bounds(width/2 - 90, height/2 - 20 + i*24, 180, 20).build());
    }
    protected void init() {
        add("Singleplayer", 0, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", 1, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        add("Options", 2, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add("Greed Settings", 3, () -> minecraft.setScreen(new MenuScreen(this)));
        add("Quit", 4, () -> minecraft.stop());
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        g.fillGradient(0, 0, width, height, 0xFF07070B, 0xFF000000 | (Config.accentColor() & 0xFCFCFC) >> 2);
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        Logo.draw(g, width/2, height/2 - 70, 6);
    }
}
