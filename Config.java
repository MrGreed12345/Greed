package greed;
import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
    public int hotbarX, hotbarY, effectsX, effectsY, infoX = 6, infoY = 6;
    public double fov = 1, fog = 1;
    public int sky = 0, accent = 0;
    public boolean info = true;
    public static final int[] SKIES = {0, 0x12001F, 0x3A0008, 0xFF77AA, 0x001B3A, 0x000000, 0x1D6B4F};
    public static final String[] SKY_NAMES = {"Vanilla","Void Purple","Blood","Pink","Midnight","Black","Emerald"};
    public static final int[] ACCENTS = {0xFF2ECC71, 0xFFE5383B, 0xFF9B5DE5, 0xFF4CC9F0, 0xFFFFC300};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("greed.json");
    public static Config c = load();
    private static Config load() {
        try { Config x = new Gson().fromJson(Files.readString(FILE), Config.class); if (x != null) return x; }
        catch (Exception ignored) {}
        return new Config();
    }
    public static void save() { try { Files.writeString(FILE, new Gson().toJson(c)); } catch (Exception e) { e.printStackTrace(); } }
    public static int accentColor() { return ACCENTS[Math.floorMod(c.accent, ACCENTS.length)]; }
}
