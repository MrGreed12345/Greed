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
            new Card("Custom Sky", 4, Items.ENDER_PEARL, () -> Config.SKY_NAMES[Math.floorMod(c.sky, 7)], () -> c.sky != 0, () -> c.sky = (c.sky + 1) % 7),
            new Card("FPS Boost", 4, Items.FEATHER, () -> "Apply", () -> false, Boost::apply),
            new Card("HUD Layout", 2, Items.PAINTING, () -> "Open", () -> false, () -> minecraft.setScreen(new HudEditor(this))),
            new Card("Reset All", 3, Items.BARRIER, () -> "Reset", () -> false, () -> Config.c = new Config())));
        Item[] icons = {Items.IRON_SWORD, Items.REDSTONE, Items.CHEST, Items.BOOK, Items.DIAMOND_SWORD, Items.TNT, Items.SPYGLASS, Items.WATER_BUCKET, Items.LEVER, Items.LODESTONE};
        String[] names = {"CPS", "Ping", "Memory", "Playtime", "Combo", "TNT Timer", "Zoom", "No Rain", "Drop Lock", "Waypoint"};
        int[] cats = {2, 2, 2, 2, 3, 3, 3, 4, 3, 4};
        for (int i = 0; i < names.length; i++) {
            String n = names[i];
            list.add(toggle(n, cats[i], icons[i], () -> c.on.contains(n), () -> Config.flip(c.on, n)));
        }
        return list;
    }
    private int cardX(int i) { return left + 6 + (i % 4) * (cw + 4); }
    private int cardY(int i) { return top + 30 + (i / 4) * (ch + 4); }
    private GoldWidget button(int x, int y, int w, String t, boolean lit, Runnable r) {
        GoldWidget b = new GoldWidget(x, y, w, t, () -> { r.run(); if (minecraft.screen == this) rebuildWidgets(); });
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
            boolean match = tab == 0 || (tab == 1 ? List.of("CPS", "Ping", "Memory", "Playtime", "Combo", "TNT Timer", "Zoom", "No Rain", "Drop Lock", "Waypoint").contains(k.name()) : k.cat() == tab);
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
                boolean gear = k.name().equals("Crosshair") || k.cat() == 2;
                if (gear) button(x, y, 20, "⚙", false, () -> minecraft.setScreen(k.name().equals("Crosshair") ? new CrosshairScreen(this) : new HudEditor(this)));
                button(gear ? x + 22 : x, y, gear ? w - 22 : w, k.label().get(), k.lit().getAsBoolean(), k.click());
            }
        }
    }
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll = Math.max(0, scroll - (int)Math.signum(sy));
        rebuildWidgets();
        return true;
    }
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        if (minecraft.level == null) Art.draw(g, "greed_loading", width, height);
        g.fillGradient(0, 0, width, height, minecraft.level == null ? 0xEA000000 : 0xB0000000, 0xE8100B02);
        int ph = 30 + rows * (ch + 4) + 2;
        GoldWidget.round(g, left - 1, top - 1, pw + 2, ph + 2, 0xFF8F6F25, 0xFF2E2816);
        GoldWidget.round(g, left, top, pw, ph, 0xFA1A191E, 0xFA111014);
        g.fill(left + 6, top + 27, left + pw - 6, top + 28, 0xFF33313A);
        g.renderItem(Items.SKELETON_SKULL.getDefaultInstance(), left, top - 20);
        g.drawString(font, Component.literal("GREED MOD MENU").withStyle(ChatFormatting.BOLD), left + 20, top - 16, 0xFFE8C766);
        String info = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")) + "   " + minecraft.getUser().getName();
        int iw = font.width(info) + 12;
        GoldWidget.round(g, left + pw - iw, top - 21, iw, 17, 0xF0232229, 0xF018171C);
        g.drawString(font, info, left + pw - iw + 6, top - 16, 0xFFE8C766);
        for (int i = 0; i < shown.size(); i++) {
            int x = cardX(i), y = cardY(i);
            boolean over = mx >= x && mx < x + cw && my >= y && my < y + ch;
            GoldWidget.round(g, x, y, cw, ch, over ? 0xFFD9B14A : 0xFF3A3842, over ? 0xFF7A5C18 : 0xFF2A2931);
            GoldWidget.round(g, x + 1, y + 1, cw - 2, ch - 2, 0xFF222127, 0xFF1A191E);
            g.drawString(font, shown.get(i).name(), x + 5, y + 6, 0xFFF2EFE6, false);
            g.pose().pushMatrix();
            g.pose().translate(x + cw / 2f, y + 31);
            g.pose().scale(1.6f, 1.6f);
            g.renderItem(shown.get(i).icon().getDefaultInstance(), -8, -8);
            g.pose().popMatrix();
        }
        if (total > rows) {
            int track = rows * (ch + 4) - 4, bar = track * rows / total, by = top + 30 + (track - bar) * scroll / (total - rows);
            g.fill(left + pw - 4, by, left + pw - 2, by + bar, 0xFFB89540);
        }
        if (shown.isEmpty()) g.drawCenteredString(font, "Nothing found", width / 2, top + 44, 0xFF8A8790);
        g.drawCenteredString(font, "Greed Client 1.21.11", width / 2, top + ph + 6, 0xFFB89540);
    }
    public void onClose() { Config.save(); minecraft.setScreen(parent); }
}
