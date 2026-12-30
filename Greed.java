package greed;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
public class Greed implements ClientModInitializer {
    public static boolean looking;
    public static float lookYaw, lookPitch;
    private static CameraType before;
    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }
    public void onInitializeClient() {
        Extras.init();
        KeyMapping menu = key("Greed Menu", GLFW.GLFW_KEY_RIGHT_SHIFT), look = key("Greed Freelook", GLFW.GLFW_KEY_LEFT_ALT);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen(null));
            if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MainMenu());
            boolean want = Config.c.freelook && look.isDown() && mc.screen == null && mc.player != null;
            if (want && !looking) { before = mc.options.getCameraType(); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            if (!want && looking) { mc.options.setCameraType(before); lookYaw = lookPitch = 0; }
            looking = want;
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("greed", "info"), (g, dt) -> hud(g));
    }
    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.c;
        if (mc.player == null) return;
        List<String> lines = new ArrayList<>();
        if (c.fps) lines.add("FPS " + mc.getFps());
        if (c.coords) lines.add(String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        if (c.armor) {
            net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                net.minecraft.world.item.ItemStack s = mc.player.getItemBySlot(slots[i]);
                g.renderItem(s, c.armorX, c.armorY + i * 18);
                g.renderItemDecorations(mc.font, s, c.armorX, c.armorY + i * 18);
            }
        }
        Extras.lines(mc, lines);
        for (int i = 0; i < lines.size(); i++) box(g, c.infoX, c.infoY + i * 15, mc.font.width(lines.get(i)) + 12, 14, lines.get(i), false);
        if (c.keys) {
            box(g, c.keysX + 22, c.keysY, 20, 20, "W", mc.options.keyUp.isDown());
            box(g, c.keysX, c.keysY + 22, 20, 20, "A", mc.options.keyLeft.isDown());
            box(g, c.keysX + 22, c.keysY + 22, 20, 20, "S", mc.options.keyDown.isDown());
            box(g, c.keysX + 44, c.keysY + 22, 20, 20, "D", mc.options.keyRight.isDown());
            box(g, c.keysX, c.keysY + 44, 64, 12, "SPACE", mc.options.keyJump.isDown());
        }
    }
    public static void box(GuiGraphics g, int x, int y, int w, int h, String text, boolean on) {
        g.fill(x, y, x + w, y + h, 0xFFC9971F);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, on ? 0xFFC9971F : 0xEE0C0A07);
        g.drawCenteredString(Minecraft.getInstance().font, text, x + w / 2, y + (h - 8) / 2, on ? 0xFF120D02 : 0xFFFFE6A0);
    }
}
