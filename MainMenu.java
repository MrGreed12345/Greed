package greed;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public class MainMenu extends Screen {
    public MainMenu() { super(Component.literal("Greed Client")); }
    private void add(String t, int x, int y, int w, Runnable run) {
        addRenderableWidget(new AbstractWidget(x, y, w, 20, Component.literal(t)) {
            public void onClick(MouseButtonEvent e, boolean dbl) { run.run(); }
            protected void renderWidget(GuiGraphics g, int mx, int my, float d) {
                box(g, getX(), getY(), getWidth(), getHeight(), isHoveredOrFocused() ? 0x99553F00 : 0x77100C08, isHoveredOrFocused() ? Logo.GOLD : 0xFF4A3A10);
                g.drawCenteredString(font, getMessage(), getX() + getWidth()/2, getY() + 6, 0xFFF5F0E0);
            }
            protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
        });
    }
    private static void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(x, y, x+w, y+h, fill);
        g.fill(x, y, x+w, y+1, edge); g.fill(x, y+h-1, x+w, y+h, edge);
        g.fill(x, y, x+1, y+h, edge); g.fill(x+w-1, y, x+w, y+h, edge);
    }
    private int top() { return Math.max(4, height/2 - 108); }
    protected void init() {
        int x = width/2 - 90, y = top() + 98;
        add("SINGLEPLAYER", x, y, 180, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        add("MULTIPLAYER", x, y+23, 180, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        add("REALMS", x, y+46, 180, () -> minecraft.setScreen(new RealmsMainScreen(this)));
        add("OPTIONS", x, y+69, 180, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add("QUIT", x, y+92, 180, () -> minecraft.stop());
        if (width > 440) add("OPEN SETTINGS", width - 110, height/2 + 6, 98, () -> minecraft.setScreen(new MenuScreen(this)));
        else add("GREED", width - 56, 4, 52, () -> minecraft.setScreen(new MenuScreen(this)));
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        Logo.galaxy(g, width, height);
        if (width <= 440) return;
        int y = height/2 - 40;
        box(g, 6, y, 104, 30, 0x88100C08, Logo.GOLD);
        g.drawString(font, "USER: " + minecraft.getUser().getName(), 11, y+5, Logo.GOLD);
        g.drawString(font, "BUILD: 1.1", 11, y+17, 0xFFF5F0E0);
        box(g, width - 116, y, 110, 74, 0x88100C08, Logo.GOLD);
        g.drawString(font, "FOV  " + Math.round(Config.c.fov*100) + "%", width-109, y+7, 0xFFF5F0E0);
        g.drawString(font, "FOG  " + Math.round(Config.c.fog*100) + "%", width-109, y+19, 0xFFF5F0E0);
        g.drawString(font, "SKY  " + Config.SKY_NAMES[Math.floorMod(Config.c.sky, 7)], width-109, y+31, 0xFFF5F0E0);
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        Logo.full(g, width/2, top(), 3, 5);
    }
}
