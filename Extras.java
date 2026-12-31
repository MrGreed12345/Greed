package greed;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import org.lwjgl.glfw.GLFW;
public class Extras {
    public static boolean zoom;
    private static final long START = System.currentTimeMillis();
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;
    private static int combo;
    private static long lastHit;
    private static double reach;
    private static net.minecraft.world.entity.LivingEntity target;
    private static float lastHp;
    private static final List<float[]> damage = new ArrayList<>();
    private static final List<Long> damageAt = new ArrayList<>();
    public static void drawDamage(net.minecraft.client.gui.GuiGraphics g) {
        long now = System.currentTimeMillis();
        while (!damageAt.isEmpty() && now - damageAt.get(0) > 900) { damageAt.remove(0); damage.remove(0); }
        for (int i = 0; i < damage.size(); i++)
            g.drawString(Minecraft.getInstance().font, String.format("-%.1f", damage.get(i)[0]),
                g.guiWidth() / 2 + 12, g.guiHeight() / 2 - 8 - (int)((now - damageAt.get(i)) / 40), 0xFFFF5555);
    }
    private static KeyMapping key(String n, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(n, InputConstants.Type.KEYSYM, code, KeyMapping.Category.MISC));
    }
    public static void init() {
        KeyMapping zoomKey = key("Greed Zoom (hold)", GLFW.GLFW_KEY_V), point = key("Greed Waypoint", GLFW.GLFW_KEY_B);
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (target != null) {
                float hp = target.getHealth();
                if (Config.c.on.contains("Damage Numbers") && hp < lastHp - 0.05f) { damage.add(new float[]{lastHp - hp}); damageAt.add(System.currentTimeMillis()); }
                lastHp = hp;
                if (target.isRemoved() || System.currentTimeMillis() - lastHit > 1500) target = null;
            }
            zoom = Config.c.on.contains("Zoom") && zoomKey.isDown() && mc.screen == null;
            if (Config.c.on.contains("Drop Lock")) while (mc.options.keyDrop.consumeClick()) {}
            if (mc.player != null && mc.player.hurtTime > 0) combo = 0;
            while (point.consumeClick()) if (mc.player != null) {
                Config c = Config.c;
                String dim = mc.level.dimension().toString();
                // pressing the key while standing on the waypoint removes it
                c.hasWaypoint = !(c.hasWaypoint && dim.equals(c.wdim) && mc.player.distanceToSqr(c.wx, c.wy, c.wz) < 9);
                c.wx = mc.player.getX(); c.wy = mc.player.getY(); c.wz = mc.player.getZ(); c.wdim = dim; Config.save();
            }
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide()) {
                long now = System.currentTimeMillis();
                combo = now - lastHit < 2000 ? combo + 1 : 1;
                lastHit = now;
                if (entity instanceof net.minecraft.world.entity.LivingEntity le) { target = le; lastHp = le.getHealth(); }
                reach = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                Minecraft mc = Minecraft.getInstance();
                if (Config.c.on.contains("Hit Sound")) mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, Config.c.hitPitch, 0.5f));
                if (Config.c.on.contains("Hit Particles")) mc.particleEngine.createTrackingEmitter(entity, switch (Config.c.hitParticle) {
                    case 1 -> net.minecraft.core.particles.ParticleTypes.ENCHANTED_HIT;
                    case 2 -> net.minecraft.core.particles.ParticleTypes.FLAME;
                    default -> net.minecraft.core.particles.ParticleTypes.CRIT;
                });
            }
            return InteractionResult.PASS;
        });
    }
    public static void lines(Minecraft mc, List<String> out) {
        Set<String> on = Config.c.on;
        long now = System.currentTimeMillis();
        boolean down = mc.screen == null && GLFW.glfwGetMouseButton(mc.getWindow().handle(), 0) == GLFW.GLFW_PRESS;
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        if (on.contains("Clock")) out.add(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern(Config.c.clock12 ? "h:mm a" : "HH:mm")));
        if (on.contains("Direction")) out.add("Facing " + mc.player.getDirection().getName());
        if (on.contains("Potion Effects")) for (var e : mc.player.getActiveEffects()) {
            int s = e.getDuration() / 20;
            out.add(e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  "
                + (e.isInfiniteDuration() ? "--:--" : String.format("%d:%02d", s / 60, s % 60)));
        }
        if (on.contains("Target Info") && mc.crosshairPickEntity instanceof net.minecraft.world.entity.LivingEntity t && !t.isInvisible())
            out.add(String.format("%s  %.0f / %.0f HP", t.getName().getString(), t.getHealth(), t.getMaxHealth()));
        if (on.contains("CPS")) out.add("CPS " + clicks.size());
        if (on.contains("Ping") && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) out.add("Ping " + info.getLatency() + " ms");
        }
        if (on.contains("Memory")) { Runtime r = Runtime.getRuntime(); out.add("RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB"); }
        if (on.contains("Playtime")) { long s = (now - START) / 1000; out.add(String.format("Played %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)); }
        if (on.contains("Combo")) out.add(String.format("Combo %d | Reach %.2f", now - lastHit < 2000 ? combo : 0, reach));
        if (on.contains("TNT Timer")) for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof PrimedTnt t && e.distanceTo(mc.player) < 32) { out.add(String.format("TNT %.1fs", t.getFuse() / 20.0)); break; }
        if (on.contains("Waypoint") && Config.c.hasWaypoint && mc.level.dimension().toString().equals(Config.c.wdim)) {
            Config c = Config.c;
            out.add(String.format("Waypoint %.0fm (%.0f %.0f %.0f)", Math.sqrt(mc.player.distanceToSqr(c.wx, c.wy, c.wz)), c.wx, c.wy, c.wz));
        }
    }
}
