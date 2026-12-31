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
            Hooks.tick(mc);
            while (menu.consumeClick()) mc.setScreen(new MenuScreen(null));
            if (mc.level != null) MainMenu.useVanilla = false;
            if (Config.c.customMenu && !MainMenu.useVanilla && mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MainMenu());
            boolean want = Config.c.freelook && look.isDown() && mc.screen == null && mc.player != null;
            if (want && !looking) { before = mc.options.getCameraType(); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            if (!want && looking) { mc.options.setCameraType(before); lookYaw = lookPitch = 0; }
            looking = want;
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("greed", "info"), (g, dt) -> hud(g));
    }
    private static void hud(GuiGraphics g) { Hud.render(g); }
    public static void box(GuiGraphics g, int x, int y, int w, int h, String text, boolean on) {
        GoldWidget.round(g, x, y, w, h, on ? 0xD0FFFFFF : (int)(Config.c.hudBg * 255) << 24, on ? 0xD0FFFFFF : (int)(Config.c.hudBg * 255) << 24);
        g.drawCenteredString(Minecraft.getInstance().font, text, x + w / 2, y + (h - 8) / 2, on ? 0xFF17171B : 0xFF000000 | Config.c.hudColor);
    }
}
