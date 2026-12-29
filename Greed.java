package greed;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
public class Greed implements ClientModInitializer {
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping("Greed Menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen(null));
            if (mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new MainMenu());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("greed", "info"), (g, dt) -> drawInfo(g));
    }
    public static void drawInfo(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.c;
        if (!c.info || mc.player == null) return;
        String a = "GREED | " + mc.getFps() + " fps";
        String b = String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        int w = Math.max(mc.font.width(a), mc.font.width(b)) + 12;
        g.fill(c.infoX, c.infoY, c.infoX + w, c.infoY + 26, 0xAA0B0B10);
        g.fill(c.infoX, c.infoY, c.infoX + 2, c.infoY + 26, Config.accentColor());
        g.drawString(mc.font, a, c.infoX + 7, c.infoY + 4, Config.accentColor());
        g.drawString(mc.font, b, c.infoX + 7, c.infoY + 15, 0xFFFFFFFF);
    }
}
