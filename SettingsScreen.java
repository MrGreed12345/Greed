package greed;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
public class SettingsScreen extends Screen {
    private static final List<String> INFO = List.of("FPS", "Coordinates", "CPS", "Ping", "Memory", "Playtime", "Combo", "TNT Timer", "Potion Effects", "Direction", "Clock", "Target Info");
    private final Screen parent;
    private final String module;
    private int row, swatch = -1;
    private String open;
    private KeyMapping binding;
    public SettingsScreen(Screen parent, String module) { super(Component.literal(module + " settings")); this.parent = parent; this.module = module; }
    public static boolean has(String n) { return INFO.contains(n) || List.of("Keystrokes", "Armor Status", "Crosshair", "Freelook", "Zoom", "Waypoint", "Custom Sky", "Settings", "Inventory", "Hit Sound", "Hit Particles", "Chat").contains(n); }
    private int next() { return 40 + 22 * row++; }
    private void button(String label, Runnable r) {
        addRenderableWidget(new GoldWidget(width/2 - 100, next(), 200, label, () -> { r.run(); if (minecraft.screen == this) rebuildWidgets(); }));
    }
    private void slider(String name, double min, double max, double now, DoubleConsumer set) {
        addRenderableWidget(new GoldWidget(width/2 - 100, next(), 200, name, min, max, now, set));
    }
    private void color(IntSupplier get, IntConsumer set) {
        String[] names = {"Red", "Green", "Blue"};
        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            slider(names[i], 0, 1, (get.getAsInt() >> shift & 255) / 255.0,
                v -> set.accept(get.getAsInt() & ~(255 << shift) | (int)Math.round(v * 255) << shift));
        }
    }
    private void dropdown(String name, String[] options, int current, IntConsumer set) {
        if (!name.equals(open)) { button(name + ": " + options[current] + "  ▼", () -> open = name); return; }
        for (int i = 0; i < options.length; i++) {
            int n = i;
            button((i == current ? "> " : "") + options[i], () -> { set.accept(n); open = null; });
        }
    }
    private KeyMapping mapping(String name) {
        for (KeyMapping k : minecraft.options.keyMappings) if (k.getName().equals(name)) return k;
        return null;
    }
    private void key(String name) {
        KeyMapping k = mapping(name);
        if (k != null) button(binding == k ? "Press a key (Esc cancels)" : "Key: " + k.getTranslatedKeyMessage().getString(), () -> binding = k);
    }
    private String keyName() {
        return switch (module) { case "Freelook" -> "Greed Freelook"; case "Zoom" -> "Greed Zoom (hold)"; case "Waypoint" -> "Greed Waypoint"; case "Settings" -> "Greed Menu"; default -> ""; };
    }
    protected void init() {
        Config c = Config.c;
        row = 0; swatch = -1;
        if (open != null) {
            if (open.equals("Sky")) dropdown("Sky", Config.SKY_NAMES, Math.floorMod(c.sky, 8), v -> c.sky = v);
            if (open.equals("Size")) dropdown("Size", new String[]{"Small", "Medium", "Large"}, c.crossSize - 1, v -> c.crossSize = v + 1);
            if (open.equals("Format")) dropdown("Format", new String[]{"24 hour", "12 hour"}, c.clock12 ? 1 : 0, v -> c.clock12 = v == 1);
            if (open.equals("Background")) dropdown("Background", new String[]{"Panorama", "Dark"}, c.menuBackground == 0 ? 0 : 1, v -> c.menuBackground = v);
            if (open.equals("Particle")) dropdown("Particle", new String[]{"Critical", "Enchanted", "Flame"}, c.hitParticle, v -> c.hitParticle = v);
            return;
        }
        if (module.equals("Chat")) {
            chat("Chat size", minecraft.options.chatScale());
            chat("Chat width", minecraft.options.chatWidth());
            chat("Text opacity", minecraft.options.chatOpacity());
            chat("Background", minecraft.options.textBackgroundOpacity());
        }
        if (module.equals("Inventory")) slider("Size", 0.5, 2, c.invS, v -> Hud.setScale(3, (float)v));
        if (module.equals("Hit Sound")) slider("Pitch", 0.5, 2, c.hitPitch, v -> c.hitPitch = (float)v);
        if (module.equals("Hit Particles")) dropdown("Particle", new String[]{"Critical", "Enchanted", "Flame"}, c.hitParticle, v -> c.hitParticle = v);
        if (module.equals("Settings")) {
            button("Custom main menu: " + (c.customMenu ? "On" : "Off"), () -> c.customMenu = !c.customMenu);
            button("Menu animations: " + (c.anims ? "On" : "Off"), () -> c.anims = !c.anims);
            dropdown("Background", new String[]{"Panorama", "Dark"}, c.menuBackground == 0 ? 0 : 1, v -> c.menuBackground = v);
        }
        if (INFO.contains(module) || module.equals("Keystrokes")) {
            int el = module.equals("Keystrokes") ? 1 : 0;
            if (module.equals("Clock")) dropdown("Format", new String[]{"24 hour", "12 hour"}, c.clock12 ? 1 : 0, v -> c.clock12 = v == 1);
            slider("Size", 0.5, 2, Hud.scale(el), v -> Hud.setScale(el, (float)v));
            slider("Background", 0, 1, c.hudBg, v -> c.hudBg = (float)v);
            swatch = 40 + 22 * row;
            color(() -> Config.c.hudColor, v -> Config.c.hudColor = v);
        }
        if (module.equals("Armor Status")) slider("Size", 0.5, 2, c.armorS, v -> Hud.setScale(2, (float)v));
        if (module.equals("Crosshair")) {
            button("Draw crosshair", () -> minecraft.setScreen(new CrosshairScreen(this)));
            dropdown("Size", new String[]{"Small", "Medium", "Large"}, c.crossSize - 1, v -> c.crossSize = v + 1);
            swatch = 40 + 22 * row;
            color(() -> Config.c.crossRGB, v -> Config.c.crossRGB = v);
        }
        if (module.equals("Custom Sky")) {
            dropdown("Sky", Config.SKY_NAMES, Math.floorMod(c.sky, 8), v -> c.sky = v);
            if (c.sky == 7) { swatch = 40 + 22 * row; color(() -> Config.c.skyRGB, v -> Config.c.skyRGB = v); }
        }
        if (module.equals("Zoom")) slider("Zoom", 2, 10, c.zoomAmount, v -> c.zoomAmount = (float)v);
        if (!keyName().isEmpty()) key(keyName());
        button("Reset these settings", this::reset);
        button("Done", this::onClose);
    }
    private void chat(String name, net.minecraft.client.OptionInstance<Double> option) {
        slider(name, 0, 1, option.get(), v -> {
            option.set(v);
            minecraft.gui.getChat().rescaleChat();
            minecraft.options.save();
        });
    }
    private void reset() {
        Config c = Config.c, d = new Config();
        if (module.equals("Chat")) {
            minecraft.options.chatScale().set(1.0);
            minecraft.options.chatWidth().set(1.0);
            minecraft.options.chatOpacity().set(1.0);
            minecraft.options.textBackgroundOpacity().set(0.5);
            minecraft.gui.getChat().rescaleChat();
            minecraft.options.save();
        }
        if (INFO.contains(module) || module.equals("Keystrokes")) { c.hudBg = d.hudBg; c.hudColor = d.hudColor; c.clock12 = d.clock12; Hud.setScale(module.equals("Keystrokes") ? 1 : 0, 1); }
        if (module.equals("Armor Status")) c.armorS = 1;
        if (module.equals("Inventory")) c.invS = 1;
        if (module.equals("Hit Sound")) c.hitPitch = d.hitPitch;
        if (module.equals("Hit Particles")) c.hitParticle = 0;
        if (module.equals("Crosshair")) { c.crossRGB = d.crossRGB; c.crossSize = d.crossSize; c.cross = d.cross; }
        if (module.equals("Custom Sky")) { c.sky = d.sky; c.skyRGB = d.skyRGB; }
        if (module.equals("Zoom")) c.zoomAmount = d.zoomAmount;
        if (module.equals("Settings")) { c.customMenu = true; c.anims = true; c.menuBackground = 0; }
        KeyMapping k = mapping(keyName());
        if (k != null) { k.setKey(k.getDefaultKey()); KeyMapping.resetMapping(); minecraft.options.save(); }
    }
    public boolean keyPressed(KeyEvent e) {
        if (binding == null) return super.keyPressed(e);
        if (e.key() != GLFW.GLFW_KEY_ESCAPE) { binding.setKey(InputConstants.getKey(e)); KeyMapping.resetMapping(); minecraft.options.save(); }
        binding = null;
        rebuildWidgets();
        return true;
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        if (minecraft.level == null) super.renderBackground(g, mx, my, d);
        g.fill(0, 0, width, height, 0x88000000);
        GoldWidget.round(g, width/2 - 120, 16, 240, Math.max(60, 22 * row + 34), 0xF0151519, 0xF0151519);
        g.drawCenteredString(font, title, width/2, 26, 0xFFD9AA35);
        if (swatch >= 0 && open == null) {
            int rgb = module.equals("Crosshair") ? Config.c.crossRGB : module.equals("Custom Sky") ? Config.c.skyRGB : Config.c.hudColor;
            g.fill(width/2 + 104, swatch + 2, width/2 + 116, swatch + 64, 0xFF000000 | rgb);
        }
        if (INFO.contains(module) || module.equals("Keystrokes")) g.drawCenteredString(font, "Color and background apply to all HUD boxes", width/2, height - 24, 0xFF9A9AA2);
        KeyMapping k = mapping(keyName());
        if (k != null && !k.isUnbound()) for (KeyMapping other : minecraft.options.keyMappings)
            if (other != k && k.same(other)) { g.drawCenteredString(font, "This key is also used by another control", width/2, height - 12, 0xFFFF7070); break; }
    }
    public void onClose() {
        if (open != null) { open = null; rebuildWidgets(); return; }
        Config.save();
        minecraft.setScreen(parent);
    }
}
