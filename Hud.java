package greed;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public class Hud {
    public static final String[] NAMES = {"Info", "Keystrokes", "Armor", "Inventory"};
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static float scale(int i) { Config c = Config.c; return switch (i) { case 0 -> c.infoS; case 1 -> c.keysS; case 2 -> c.armorS; default -> c.invS; }; }
    public static void setScale(int i, float s) {
        Config c = Config.c;
        s = Math.max(0.5f, Math.min(2f, s));
        switch (i) { case 0 -> c.infoS = s; case 1 -> c.keysS = s; case 2 -> c.armorS = s; default -> c.invS = s; }
    }
    public static boolean shown(int i) { Config c = Config.c; return switch (i) { case 0 -> c.info; case 1 -> c.keys; case 2 -> c.armor; default -> c.inv; }; }
    public static void toggle(int i) { Config c = Config.c; switch (i) { case 0 -> c.info = !c.info; case 1 -> c.keys = !c.keys; case 2 -> c.armor = !c.armor; default -> c.inv = !c.inv; } }
    public static void move(int i, int x, int y) {
        Config c = Config.c;
        switch (i) { case 0 -> { c.infoX = x; c.infoY = y; } case 1 -> { c.keysX = x; c.keysY = y; } case 2 -> { c.armorX = x; c.armorY = y; } default -> { c.invX = x; c.invY = y; } }
    }
    public static List<String> lines(boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        List<String> out = new ArrayList<>();
        if (mc.player != null) {
            if (Config.c.fps) out.add("FPS " + mc.getFps());
            if (Config.c.coords) out.add(String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            Extras.lines(mc, out);
        }
        if (preview && out.isEmpty()) { out.add("FPS 240"); out.add("XYZ 128 64 -256"); }
        return out;
    }
    // {x, y, width, height} on screen, kept inside the window whatever its size
    public static int[] bounds(int i, int sw, int sh, List<String> lines) {
        Config c = Config.c;
        int w = 64, h = 56;
        if (i == 0) {
            w = 0;
            for (String s : lines) w = Math.max(w, Minecraft.getInstance().font.width(s) + 12);
            h = lines.size() * 15;
        } else if (i == 2) { w = 16; h = 70; }
        else if (i == 3) { w = 164; h = 56; }
        w = (int)Math.ceil(w * scale(i)); h = (int)Math.ceil(h * scale(i));
        int x = i == 0 ? c.infoX : i == 1 ? c.keysX : i == 2 ? c.armorX : c.invX, y = i == 0 ? c.infoY : i == 1 ? c.keysY : i == 2 ? c.armorY : c.invY;
        return new int[]{Math.max(0, Math.min(sw - w, x)), Math.max(0, Math.min(sh - h, y)), w, h};
    }
    public static void draw(GuiGraphics g, int i, List<String> lines, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        int[] b = bounds(i, g.guiWidth(), g.guiHeight(), lines);
        g.pose().pushMatrix();
        g.pose().translate(b[0], b[1]);
        g.pose().scale(scale(i), scale(i));
        if (i == 0) for (int n = 0; n < lines.size(); n++) Greed.box(g, 0, n * 15, mc.font.width(lines.get(n)) + 12, 14, lines.get(n), false);
        else if (i == 1) {
            Greed.box(g, 22, 0, 20, 20, "W", mc.options.keyUp.isDown());
            Greed.box(g, 0, 22, 20, 20, "A", mc.options.keyLeft.isDown());
            Greed.box(g, 22, 22, 20, 20, "S", mc.options.keyDown.isDown());
            Greed.box(g, 44, 22, 20, 20, "D", mc.options.keyRight.isDown());
            Greed.box(g, 0, 44, 64, 12, "SPACE", mc.options.keyJump.isDown());
        } else if (i == 3) {
            g.fill(0, 0, 164, 56, (int)(Config.c.hudBg * 255) << 24);
            if (mc.player != null) for (int n = 0; n < 27; n++) {
                ItemStack s = mc.player.getInventory().getItem(n + 9);
                g.renderItem(s, 2 + n % 9 * 18, 2 + n / 9 * 18);
                g.renderItemDecorations(mc.font, s, 2 + n % 9 * 18, 2 + n / 9 * 18);
            }
        } else {
            ItemStack[] sample = {Items.DIAMOND_HELMET.getDefaultInstance(), Items.DIAMOND_CHESTPLATE.getDefaultInstance(), Items.DIAMOND_LEGGINGS.getDefaultInstance(), Items.DIAMOND_BOOTS.getDefaultInstance()};
            for (int n = 0; n < 4; n++) {
                ItemStack s = mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(SLOTS[n]);
                if (s.isEmpty() && preview) s = sample[n];
                g.renderItem(s, 0, n * 18);
                g.renderItemDecorations(mc.font, s, 0, n * 18);
            }
        }
        g.pose().popMatrix();
    }
    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen instanceof HudEditor) return;
        Extras.drawDamage(g);
        List<String> lines = lines(false);
        for (int i = 0; i < 4; i++) if (shown(i)) draw(g, i, lines, false);
    }
}
