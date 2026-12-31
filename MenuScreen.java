package greed;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
public class MenuScreen extends Screen {
    private static final String[] TABS = {"All", "New", "HUD", "Player", "Fun"};
    private static int tab;
    private record Card(String name, int cat, Item icon, Supplier<String> label, BooleanSupplier lit, Runnable click) {}
    private final Screen parent;
    private final List<Card> shown = new ArrayList<>();
    private int left, pw, cw, ch = 68, top, rows, scroll, total;
    private static String query = "";
    private static boolean favOnly;
    private EditBox search;
    private boolean confirmReset;
    private final long opened = System.currentTimeMillis();
    private long closing;
    public void tick() {
        if (closing != 0 && System.currentTimeMillis() - closing >= 120) { Config.save(); minecraft.setScreen(parent); }
    }
    private float slide() {
        if (closing != 0) { float q = Math.min(1, (System.currentTimeMillis() - closing) / 120f); return q * q * 14; }
        float p = Math.min(1, (System.currentTimeMillis() - opened) / 160f);
        return Config.c.anims ? (1 - p) * (1 - p) * 14 : 0;
    }
    public void render(GuiGraphics g, int mx, int my, float d) {
        g.pose().pushMatrix();
        g.pose().translate(0, slide());
        super.render(g, mx, my, d);
        g.pose().popMatrix();
    }
    public MenuScreen(Screen parent) { super(Component.literal("Greed Mod Menu")); this.parent = parent; }
    private static Card toggle(String n, int cat, Item i, BooleanSupplier on, Runnable flip) {
        return new Card(n, cat, i, () -> on.getAsBoolean() ? "Enabled" : "Disabled", on, flip);
    }
    private List<Card> cards() {
        Config c = Config.c;
        List<Card> list = new ArrayList<>(List.of(
            toggle("FPS", 2, Items.CLOCK, () -> c.fps, () -> c.fps = !c.fps),
            toggle("Coordinates", 2, Items.COMPASS, () -> c.coords, () -> c.coords = !c.coords),
            toggle("Keystrokes", 2, Items.STONE_BUTTON, () -> c.keys, () -> c.keys = !c.keys),
            toggle("Armor Status", 2, Items.GOLDEN_CHESTPLATE, () -> c.armor, () -> c.armor = !c.armor),
            toggle("Crosshair", 3, Items.TARGET, () -> c.customCross, () -> c.customCross = !c.customCross),
            toggle("Freelook", 3, Items.ENDER_EYE, () -> c.freelook, () -> c.freelook = !c.freelook),
            new Card("FOV", 3, Items.SPYGLASS, null, null, null),
            new Card("Fog", 4, Items.COBWEB, null, null, null),
            new Card("Custom Sky", 4, Items.ENDER_PEARL, () -> Config.SKY_NAMES[Math.floorMod(c.sky, 8)], () -> c.sky != 0, () -> c.sky = (c.sky + 1) % 8),
            new Card("FPS Boost", 4, Items.FEATHER, Boost::label, () -> false, Boost::apply),
            new Card("HUD Layout", 2, Items.PAINTING, () -> "Open", () -> false, () -> minecraft.setScreen(new HudEditor(this))),
            new Card("Reset All", 3, Items.BARRIER, () -> confirmReset ? "Confirm?" : "Reset", () -> false, () -> {
                if (!confirmReset) { confirmReset = true; return; }
                Config old = Config.c; Config.c = new Config(); Config.c.favs = old.favs;
                Config.c.wx = old.wx; Config.c.wy = old.wy; Config.c.wz = old.wz; Config.c.wdim = old.wdim; Config.c.hasWaypoint = old.hasWaypoint;
                confirmReset = false; })));
        Item[] icons = {Items.IRON_SWORD, Items.REDSTONE, Items.CHEST, Items.BOOK, Items.DIAMOND_SWORD, Items.TNT, Items.SPYGLASS, Items.WATER_BUCKET, Items.LEVER, Items.LODESTONE};
        String[] names = {"CPS", "Ping", "Memory", "Playtime", "Combo", "TNT Timer", "Zoom", "No Rain", "Drop Lock", "Waypoint"};
        int[] cats = {2, 2, 2, 2, 3, 3, 3, 4, 3, 4};
        for (int i = 0; i < names.length; i++) {
            String n = names[i];
            list.add(toggle(n, cats[i], icons[i], () -> c.on.contains(n), () -> Config.flip(c.on, n)));
        }
        var sprint = minecraft.options.toggleSprint();
        var sneak = minecraft.options.toggleCrouch();
        list.add(toggle("Toggle Sprint", 3, Items.IRON_BOOTS, sprint::get, () -> { sprint.set(!sprint.get()); minecraft.options.save(); }));
        list.add(toggle("Toggle Sneak", 3, Items.LEATHER_BOOTS, sneak::get, () -> { sneak.set(!sneak.get()); minecraft.options.save(); }));
        list.add(toggle("Potion Effects", 2, Items.POTION, () -> c.on.contains("Potion Effects"), () -> Config.flip(c.on, "Potion Effects")));
        list.add(toggle("Direction", 2, Items.RECOVERY_COMPASS, () -> c.on.contains("Direction"), () -> Config.flip(c.on, "Direction")));
        list.add(toggle("Clock", 2, Items.CLOCK, () -> c.on.contains("Clock"), () -> Config.flip(c.on, "Clock")));
        list.add(new Card("Profile", 3, Items.WRITABLE_BOOK, () -> "Profile " + c.profile, () -> false, Config::nextProfile));
        list.add(new Card("Settings", 3, Items.COMPARATOR, () -> "Open", () -> false, () -> minecraft.setScreen(new SettingsScreen(this, "Settings"))));
        list.add(toggle("Target Info", 2, Items.NAME_TAG, () -> c.on.contains("Target Info"), () -> Config.flip(c.on, "Target Info")));
        list.add(toggle("Hide Scoreboard", 2, Items.OAK_SIGN, () -> c.on.contains("Hide Scoreboard"), () -> Config.flip(c.on, "Hide Scoreboard")));
        list.add(toggle("No Hurt Camera", 4, Items.SHIELD, () -> c.on.contains("No Hurt Camera"), () -> Config.flip(c.on, "No Hurt Camera")));
        list.add(toggle("Hit Sound", 4, Items.BELL, () -> c.on.contains("Hit Sound"), () -> Config.flip(c.on, "Hit Sound")));
        list.add(toggle("Hit Particles", 4, Items.BLAZE_POWDER, () -> c.on.contains("Hit Particles"), () -> Config.flip(c.on, "Hit Particles")));
        list.add(toggle("Inventory", 2, Items.CHEST, () -> c.inv, () -> c.inv = !c.inv));
        list.add(new Card("Screenshots", 3, Items.PAINTING, () -> "Open", () -> false, () -> minecraft.setScreen(new ScreenshotScreen(this))));
        list.add(new Card("Chat", 2, Items.WRITABLE_BOOK, () -> "Open", () -> false, () -> minecraft.setScreen(new SettingsScreen(this, "Chat"))));
        list.add(toggle("Damage Numbers", 2, Items.REDSTONE, () -> c.on.contains("Damage Numbers"), () -> Config.flip(c.on, "Damage Numbers")));
        return list;
    }
    private int cardX(int i) { return left + 6 + (i % 4) * (cw + 4); }
    private int cardY(int i) { return top + 30 + (i / 4) * (ch + 4); }
    private GoldWidget button(int x, int y, int w, String t, boolean lit, Runnable r) {
        GoldWidget b = new GoldWidget(x, y, w, t, () -> { r.run(); Config.save(); if (minecraft.screen == this) rebuildWidgets(); });
        b.lit = lit;
        return addRenderableWidget(b);
    }
    protected void init() {
        Config c = Config.c;
        pw = Math.min(width - 12, 440); left = (width - pw) / 2; cw = (pw - 24) / 4;
        rows = Math.max(1, Math.min(3, (height - 70) / (ch + 4)));
        top = Math.max(24, (height - (30 + rows * (ch + 4))) / 2);
        for (int i = 0; i < TABS.length; i++) {
            int t = i;
            button(left + 6 + i * 44, top + 5, 42, TABS[i], tab == i, () -> { tab = t; scroll = 0; });
        }
        search = new EditBox(font, left + 232, top + 7, pw - 290, 16, Component.literal("Search"));
        search.setValue(query);
        search.setHint(Component.literal("Search"));
        search.setResponder(q -> { query = q; scroll = 0; rebuildWidgets(); setFocused(search); });
        addRenderableWidget(search);
        button(left + pw - 52, top + 5, 22, "♥", favOnly, () -> { favOnly = !favOnly; scroll = 0; });
        button(left + pw - 26, top + 5, 20, "X", false, this::onClose);
        List<Card> all = new ArrayList<>();
        for (Card k : cards()) {
            boolean match = tab == 0 || (tab == 1 ? List.of("CPS", "Ping", "Memory", "Playtime", "Combo", "TNT Timer", "Zoom", "No Rain", "Drop Lock", "Waypoint", "Toggle Sprint", "Toggle Sneak", "Potion Effects", "Direction", "Clock", "Profile", "Target Info", "Hide Scoreboard", "No Hurt Camera", "Hit Sound", "Hit Particles", "Inventory", "Screenshots", "Chat", "Damage Numbers").contains(k.name()) : k.cat() == tab);
            if (match && (!favOnly || c.favs.contains(k.name())) && k.name().toLowerCase().contains(query.toLowerCase())) all.add(k);
        }
        total = (all.size() + 3) / 4;
        scroll = Math.max(0, Math.min(scroll, (all.size() + 3) / 4 - rows));
        shown.clear();
        shown.addAll(all.subList(scroll * 4, Math.min(all.size(), (scroll + rows) * 4)));
        for (int i = 0; i < shown.size(); i++) {
            Card k = shown.get(i);
            int x = cardX(i) + 4, y = cardY(i) + ch - 23, w = cw - 8;
            button(x + w - 16, cardY(i) + 2, 16, "♥", c.favs.contains(k.name()), () -> Config.flip(c.favs, k.name()));
            if (k.name().equals("FOV")) addRenderableWidget(new GoldWidget(x, y, w, "FOV", 0.5, 1.5, c.fov, v -> Config.c.fov = v));
            else if (k.name().equals("Fog")) addRenderableWidget(new GoldWidget(x, y, w, "Fog", 0.1, 3, c.fog, v -> Config.c.fog = v));
            else {
                boolean gear = SettingsScreen.has(k.name()) && !k.name().equals("Settings");
                if (gear) button(x, y, 20, "⚙", false, () -> minecraft.setScreen(new SettingsScreen(this, k.name())));
                boolean broken = Hooks.missing(k.name());
                button(gear ? x + 22 : x, y, gear ? w - 22 : w, broken ? "Unavailable" : k.label().get(), !broken && k.lit().getAsBoolean(), k.click()).active = !broken;
            }
        }
    }
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll = Math.max(0, scroll - (int)Math.signum(sy));
        rebuildWidgets();
        return true;
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        if (minecraft.level == null) super.renderBackground(g, mx, my, d);
        g.fill(0, 0, width, height, 0x66000000);
        g.pose().pushMatrix();
        g.pose().translate(0, slide());
        int ph = 30 + rows * (ch + 4) + 2;
        GoldWidget.round(g, left, top, pw, ph, 0xE8151519, 0xE8151519);
        g.fill(left + 6, top + 27, left + pw - 6, top + 28, 0x22FFFFFF);
        g.drawString(font, Component.literal("GREED CLIENT").withStyle(ChatFormatting.BOLD), left + 2, top - 12, 0xFFFFFFFF);
        String info = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "  " + minecraft.getUser().getName();
        g.drawString(font, info, left + pw - 2 - font.width(info), top - 12, 0xFFB5B5BD);
        for (int i = 0; i < shown.size(); i++) {
            int x = cardX(i), y = cardY(i);
            boolean over = mx >= x && mx < x + cw && my >= y && my < y + ch;
            int bg = over ? 0xF02E2E35 : 0xF0212126;
            GoldWidget.round(g, x, y, cw, ch, bg, bg);
            g.pose().pushMatrix();
            g.pose().translate(x + cw / 2f, y + 21);
            g.pose().scale(1.5f, 1.5f);
            g.renderItem(shown.get(i).icon().getDefaultInstance(), -8, -8);
            g.pose().popMatrix();
            g.drawCenteredString(font, shown.get(i).name(), x + cw / 2, y + 36, 0xFFFFFFFF);
        }
        for (int i = 0; i < shown.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + cw && my >= y && my < y + ch) g.drawCenteredString(font, info(shown.get(i).name()), width / 2, Math.min(height - 10, top + ph + 5), 0xFFE8C766);
        }
        if (total > rows) {
            int track = rows * (ch + 4) - 4, bar = track * rows / total, by = top + 30 + (track - bar) * scroll / (total - rows);
            g.fill(left + pw - 4, by, left + pw - 2, by + bar, 0x88FFFFFF);
        }
        if (shown.isEmpty()) g.drawCenteredString(font, "Nothing found", width / 2, top + 44, 0xFF8A8790);
        g.pose().popMatrix();
    }
    private static String info(String n) {
        return switch (n) {
            case "FPS" -> "Shows your frames per second";
            case "Coordinates" -> "Shows your X, Y and Z";
            case "Keystrokes" -> "Shows WASD and Space as you press them";
            case "Armor Status" -> "Shows worn armor and durability";
            case "Crosshair" -> "Use your own drawn crosshair";
            case "Freelook" -> "Hold Left Alt to look around. Some servers ban it";
            case "FOV" -> "Widens or narrows your view";
            case "Fog" -> "Changes fog distance in open air";
            case "Custom Sky" -> "Recolors the sky";
            case "FPS Boost" -> "Lowers video settings for speed. Click again to undo";
            case "HUD Layout" -> "Drag your HUD elements around";
            case "Reset All" -> "Restores default settings";
            case "CPS" -> "Counts left clicks per second";
            case "Ping" -> "Shows your server latency";
            case "Memory" -> "Shows memory in use";
            case "Playtime" -> "Time since Minecraft started";
            case "Combo" -> "Counts consecutive attacks and their distance";
            case "TNT Timer" -> "Fuse time of nearby TNT";
            case "Zoom" -> "Hold V to zoom";
            case "No Rain" -> "Hides rain on your screen";
            case "Drop Lock" -> "Stops the drop key from throwing items";
            case "Waypoint" -> "Press B to set, press again there to remove";
            case "Toggle Sprint" -> "Press sprint once to keep sprinting";
            case "Toggle Sneak" -> "Press sneak once to keep sneaking";
            case "Potion Effects" -> "Lists active effects and time left";
            case "Direction" -> "Shows which way you face";
            case "Clock" -> "Shows your computer's time";
            case "Settings" -> "Menu key, main menu and animations";
            case "Target Info" -> "Name and health of what you aim at";
            case "Hide Scoreboard" -> "Hides the sidebar scoreboard";
            case "No Hurt Camera" -> "Stops the screen tilting when you are hit";
            case "Hit Sound" -> "Plays a sound when you attack";
            case "Hit Particles" -> "Extra particles on what you attack";
            case "Inventory" -> "Shows your inventory on the HUD";
            case "Screenshots" -> "Browse and delete your screenshots";
            case "Chat" -> "Chat size, width and opacity";
            case "Damage Numbers" -> "Shows health lost by what you hit";
            case "Profile" -> "Switch between 3 saved setups";
            default -> "";
        };
    }
    public void onClose() {
        if (Config.c.anims && closing == 0) { closing = System.currentTimeMillis(); return; }
        Config.save();
        minecraft.setScreen(parent);
    }
}
