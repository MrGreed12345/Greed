package greed;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
public class Art {
    private static final Set<String> LOADED = new HashSet<>();
    public static int[] rect(int sw, int sh) {
        double s = Math.max(sw / 1290.0, sh / 650.0);
        int w = (int)Math.ceil(1290 * s), h = (int)Math.ceil(650 * s);
        return new int[]{(sw - w) / 2, (sh - h) / 2, w, h};
    }
    public static void draw(GuiGraphics g, String name, int sw, int sh) {
        Identifier id = Identifier.fromNamespaceAndPath("greed", name);
        if (LOADED.add(name)) {
            try (InputStream in = Art.class.getResourceAsStream("/" + name + ".png")) {
                NativeImage img = NativeImage.read(in);
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> name, img));
            } catch (Exception e) { e.printStackTrace(); }
        }
        g.fill(0, 0, sw, sh, 0xFF000000);
        int[] r = rect(sw, sh);
        g.blit(RenderPipelines.GUI_TEXTURED, id, r[0], r[1], 0f, 0f, r[2], r[3], r[2], r[3]);
    }
}
