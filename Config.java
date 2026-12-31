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
    public String wdim = "";
    public int profile = 1;
    public int hudColor = 0xFFFFFF, crossRGB = 0xFFFFFF, skyRGB = 0x3050A0, crossSize = 1;
    public float hudBg = 0.5f, zoomAmount = 4;
    public boolean clock12, customMenu = true, anims = true;
    public int menuBackground, hitParticle, invX = 6, invY = 190;
    public boolean inv;
    public float invS = 1, hitPitch = 1.4f;
    public int skyColor() { int i = Math.floorMod(sky, 8); return i == 7 ? skyRGB : SKIES[i]; }
    public float infoS = 1, keysS = 1, armorS = 1;
    public static void nextProfile() {
        try {
            Gson gson = new Gson();
            Files.writeString(FILE.resolveSibling("greed-profile" + c.profile + ".json"), gson.toJson(c));
            int n = c.profile % 3 + 1;
            Path p = FILE.resolveSibling("greed-profile" + n + ".json");
            Config x = Files.exists(p) ? gson.fromJson(Files.readString(p), Config.class) : null;
            if (x == null) x = gson.fromJson(gson.toJson(c), Config.class);
            x.fix().profile = n;
            c = x;
            save();
        } catch (Exception e) { System.out.println("[Greed] could not switch profile: " + e); }
    }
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
    public static final String[] SKY_NAMES = {"Vanilla","Void Purple","Blood","Pink","Midnight","Black","Emerald","Custom"};
    public static final int[] ACCENTS = {0xFF2ECC71, 0xFFE5383B, 0xFF9B5DE5, 0xFF4CC9F0, 0xFFFFC300};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("greed.json");
    public static Config c = load();
    private static Config load() {
        try { if (Files.exists(FILE)) { Config x = new Gson().fromJson(Files.readString(FILE), Config.class); if (x != null) return x.fix(); } }
        catch (Exception e) {
            System.out.println("[Greed] settings unreadable, backup saved as greed.json.bak");
            try { Files.copy(FILE, FILE.resolveSibling("greed.json.bak"), StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
        }
        return new Config();
    }
    private Config fix() {
        if (on == null) on = new java.util.HashSet<>();
        if (favs == null) favs = new java.util.HashSet<>();
        if (cross == null || cross.length() != 225) cross = plus();
        fov = Double.isFinite(fov) ? Math.max(0.5, Math.min(1.5, fov)) : 1;
        fog = Double.isFinite(fog) ? Math.max(0.1, Math.min(3, fog)) : 1;
        infoS = Math.max(0.5f, Math.min(2f, infoS));
        keysS = Math.max(0.5f, Math.min(2f, keysS));
        armorS = Math.max(0.5f, Math.min(2f, armorS));
        crossSize = Math.max(1, Math.min(3, crossSize));
        hudBg = Math.max(0f, Math.min(1f, hudBg));
        zoomAmount = Math.max(2f, Math.min(10f, zoomAmount));
        invS = Math.max(0.5f, Math.min(2f, invS));
        hitPitch = Math.max(0.5f, Math.min(2f, hitPitch));
        hitParticle = Math.floorMod(hitParticle, 3);
        return this;
    }
    public static void save() { try { Files.writeString(FILE, new Gson().toJson(c)); } catch (Exception e) { e.printStackTrace(); } }
    public static int accentColor() { return ACCENTS[Math.floorMod(c.accent, ACCENTS.length)]; }
}
