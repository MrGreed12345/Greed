package greed;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
public class ScreenshotScreen extends Screen {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("greed", "screenshot");
    private final Screen parent;
    private List<Path> files;
    private int index, iw, ih;
    private boolean confirm, loaded;
    public ScreenshotScreen(Screen parent) { super(Component.literal("Screenshots")); this.parent = parent; }
    protected void init() {
        if (files == null) {
            files = new ArrayList<>();
            try (var s = Files.list(minecraft.gameDirectory.toPath().resolve("screenshots"))) {
                s.filter(p -> p.toString().endsWith(".png")).sorted(Comparator.reverseOrder()).forEach(files::add);
            } catch (Exception ignored) {}
            load();
        }
        int y = height - 26, x = width / 2;
        addRenderableWidget(new GoldWidget(x - 154, y, 70, "Newer", () -> step(-1)));
        addRenderableWidget(new GoldWidget(x - 80, y, 70, "Older", () -> step(1)));
        addRenderableWidget(new GoldWidget(x - 6, y, 86, confirm ? "Confirm delete" : "Delete", this::delete));
        addRenderableWidget(new GoldWidget(x + 84, y, 70, "Done", this::onClose));
    }
    private void step(int by) {
        if (files.isEmpty()) return;
        index = Math.floorMod(index + by, files.size());
        confirm = false;
        load();
        rebuildWidgets();
    }
    private void delete() {
        if (files.isEmpty()) return;
        if (!confirm) { confirm = true; rebuildWidgets(); return; }
        try { Files.delete(files.get(index)); files.remove(index); } catch (Exception e) { e.printStackTrace(); }
        index = Math.max(0, Math.min(index, files.size() - 1));
        confirm = false;
        load();
        rebuildWidgets();
    }
    private void free() {
        if (loaded) minecraft.getTextureManager().release(ID);
        loaded = false;
    }
    private void load() {
        free();
        if (files.isEmpty()) return;
        try (InputStream in = Files.newInputStream(files.get(index))) {
            NativeImage img = NativeImage.read(in);
            iw = img.getWidth(); ih = img.getHeight();
            minecraft.getTextureManager().register(ID, new DynamicTexture(() -> "greed_screenshot", img));
            loaded = true;
        } catch (Exception e) { e.printStackTrace(); }
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        g.fill(0, 0, width, height, 0xF0121215);
        if (loaded) {
            double s = Math.min((width - 24.0) / iw, (height - 60.0) / ih);
            int w = (int)(iw * s), h = (int)(ih * s), x = (width - w) / 2, y = 22 + (height - 54 - h) / 2;
            g.blit(RenderPipelines.GUI_TEXTURED, ID, x, y, 0f, 0f, w, h, w, h);
        }
        String title = files == null || files.isEmpty() ? "No screenshots yet. Press F2 in game to take one."
            : files.get(index).getFileName() + "   " + (index + 1) + " / " + files.size();
        g.drawCenteredString(font, title, width / 2, 8, 0xFFD9AA35);
    }
    public void onClose() { free(); minecraft.setScreen(parent); }
}
