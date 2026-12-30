package greed;
import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
    public int hotbarX, hotbarY, effectsX, effectsY, infoX = 6, infoY = 6;
    public double fov = 1, fog = 1;
    public int sky = 0, accent = 4;
    public boolean info = true, fps = true, coords = true, keys = true, freelook = true, customCross = false;
    public java.util.Set<String> on = new java.util.HashSet<>(), favs = new java.util.HashSet<>();
    public double wx, wy, wz;
    public boolean hasWaypoint;
    public static void flip(java.util.Set<String> s, String k) { if (!s.remove(k)) s.add(k); }
    public boolean armor = true;
    public int armorX = 6, armorY = 110;
    public int keysX = 6, keysY = 40, crossColor = 0;
    public String cross = plus();
    public static final int[] CROSS = {0xFFFFFFFF, 0xFFFFC300, 0xFFFF3030, 0xFF30FF60, 0xFF30E0FF};
    public static String plus() {
        char[] p = "0".repeat(225).toCharArray();
        for (int i = 3; i < 12; i++) { p[7 * 15 + i] = '1'; p[i * 15 + 7] = '1'; }
        return new String(p);
    }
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
