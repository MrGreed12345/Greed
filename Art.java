package greed;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
public class Art {
    private static boolean loaded;
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("greed", "logo");
    public static void logo(GuiGraphics g, int cx, int y) {
        if (!loaded) {
            loaded = true;
            try (InputStream in = Art.class.getResourceAsStream("/greed_logo.png")) {
                Minecraft.getInstance().getTextureManager().register(LOGO, new DynamicTexture(() -> "greed_logo", NativeImage.read(in)));
            } catch (Exception e) { e.printStackTrace(); }
        }
        // wordmark first, skull underneath
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, cx - 100, y, 0f, 96f, 200, 24, 200, 120);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, cx - 100, y + 28, 0f, 0f, 200, 90, 200, 120);
    }
}
