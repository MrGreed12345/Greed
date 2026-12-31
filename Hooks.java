package greed;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
public class Hooks {
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();
    private static final String[] ALL = {"Hotbar", "Effects", "Crosshair", "FOV", "Fog", "Sky", "Camera", "Mouse", "Rain", "Scoreboard", "HurtCam"};
    private static int ticks;
    public static void ran(String n) { SEEN.add(n); }
    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.screen != null || mc.options.hideGui || ticks > 200) return;
        if (++ticks == 200) for (String n : ALL) if (!SEEN.contains(n)) System.out.println("[Greed] hook not running: " + n);
    }
    public static boolean missing(String card) {
        if (ticks < 200) return false;
        String[] need = switch (card) {
            case "Crosshair" -> new String[]{"Crosshair"};
            case "Freelook" -> new String[]{"Camera", "Mouse"};
            case "FOV", "Zoom" -> new String[]{"FOV"};
            case "Fog" -> new String[]{"Fog"};
            case "Custom Sky" -> new String[]{"Sky"};
            case "Hide Scoreboard" -> new String[]{"Scoreboard"};
            case "No Hurt Camera" -> new String[]{"HurtCam"};
            case "No Rain" -> new String[]{"Rain"};
            default -> new String[0];
        };
        for (String n : need) if (!SEEN.contains(n)) return true;
        return false;
    }
}
