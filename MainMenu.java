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
    private void add(String t, int x, int y, int w, int h, boolean label, Runnable run) {
        addRenderableWidget(new AbstractWidget(x, y, w, h, Component.literal(t)) {
            public void onClick(MouseButtonEvent e, boolean dbl) { run.run(); }
            protected void renderWidget(GuiGraphics g, int mx, int my, float d) {
                if (isHoveredOrFocused()) g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x40FFC850);
                if (label) g.drawCenteredString(font, getMessage(), getX() + getWidth()/2, getY() + 4, 0xFFFFD36A);
            }
            protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
        });
    }
    private void spot(String t, int top, Runnable run) {
        int[] r = Art.rect(width, height);
        add(t, r[0] + 484 * r[2] / 1290, r[1] + top * r[3] / 650, 322 * r[2] / 1290, 30 * r[3] / 650, false, run);
    }
    protected void init() {
        spot("Singleplayer", 266, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        spot("Multiplayer", 303, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        spot("Realms", 340, () -> minecraft.setScreen(new RealmsMainScreen(this)));
        spot("Options", 376, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        spot("Quit", 413, () -> minecraft.stop());
        add("Greed Settings", width - 94, 4, 90, 16, true, () -> minecraft.setScreen(new MenuScreen(this)));
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) { Art.draw(g, "greed_menu", width, height); }
}
