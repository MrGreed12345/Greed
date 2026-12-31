package greed;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
public class MainMenu extends Screen {
    public static boolean useVanilla;
    private static boolean faded;
    private long opened;
    public MainMenu() { super(Component.literal("Greed Client")); }
    private void add(String t, int x, int y, int w, Runnable r) { addRenderableWidget(new GoldWidget(x, y, w, t, r)); }
    private int top() { return Math.max(2, height / 2 - 116); }
    protected void init() {
        if (opened == 0) opened = System.currentTimeMillis();
        int x = width / 2 - 100, y = top() + 126;
        add("Singleplayer", x, y, 200, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", x, y + 20, 200, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        add("Realms", x, y + 40, 200, () -> minecraft.setScreen(new RealmsMainScreen(this)));
        add("Mods", x, y + 64, 64, () -> minecraft.setScreen(new MenuScreen(this)));
        add("Edit HUD", x + 68, y + 64, 64, () -> minecraft.setScreen(new HudEditor(this)));
        add("Options", x + 136, y + 64, 64, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add("Vanilla menu", x, y + 84, 98, () -> { useVanilla = true; minecraft.setScreen(new TitleScreen()); });
        add("Quit", x + 102, y + 84, 98, () -> minecraft.stop());
        add("Profile " + Config.c.profile, width - 76, 20, 72, () -> { Config.nextProfile(); rebuildWidgets(); });
    }
    public boolean shouldCloseOnEsc() { return false; }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        if (Config.c.menuBackground == 0) {
            super.renderBackground(g, mx, my, d);
            g.fillGradient(0, 0, width, height, 0x50000000, 0xD0000000);
        } else g.fill(0, 0, width, height, 0xFF121215);
        Art.logo(g, width / 2, top());
        String name = minecraft.getUser().getName();
        g.drawString(font, name, width - 6 - font.width(name), 8, 0xFFFFFFFF);
        g.drawString(font, "Greed Client  |  Minecraft 1.21.11", 4, height - 11, 0x80FFFFFF);
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        // fade in from the loading screen color, once per launch
        if (!faded && Config.c.anims) {
            float p = (System.currentTimeMillis() - opened) / 400f;
            if (p >= 1) faded = true;
            else g.fill(0, 0, width, height, (int)((1 - p) * 255) << 24 | 0x121215);
        }
    }
}
