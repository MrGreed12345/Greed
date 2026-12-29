package greed;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
public class Logo {
    public static final int GOLD = 0xFFFFC300;
    private static final int[][] GREED = {{15,16,23,17,15},{30,17,30,20,18},{31,16,30,16,31},{31,16,30,16,31},{30,17,17,17,30}};
    private static final int[][] CLIENT = {{15,16,16,16,15},{16,16,16,16,31},{31,4,4,4,31},{31,16,30,16,31},{17,25,21,19,17},{31,4,4,4,4}};
    private static final String[] SKULL = {
        "..G.....G.....G..", "..GG...GGG...GG..", "..GGG.GGGGG.GGG..", "..GGGGGGGGGGGGG..", "..GRGGGRGGGRGGG..", "..DDDDDDDDDDDDD..",
        "...SSSSSSSSSSS...", "..SSSSSSSSSSSSS..", "..SSSSSSSSSSSSS..", "..S...SSSSS...S..", "..S...SSSSS...S..", "..SS.SSS.SSS.SS..",
        "..SSSSS...SSSSS..", "...SSSSSSSSSSS...", "....S.S.S.S.S....", "....SSSSSSSSS...."};
    private static void word(GuiGraphics g, int[][] w, int cx, int y, int s, int color) {
        int x = cx - (6 * w.length - 1) * s / 2;
        for (int[] l : w) {
            for (int r = 0; r < 5; r++) for (int c = 0; c < 5; c++)
                if ((l[r] & (16 >> c)) != 0) g.fill(x+c*s, y+r*s, x+c*s+s, y+r*s+s, color);
            x += 6 * s;
        }
    }
    public static void draw(GuiGraphics g, int cx, int y, int s) { word(g, GREED, cx, y, s, GOLD); }
    public static void full(GuiGraphics g, int cx, int y, int skull, int text) {
        for (int r = 0; r < SKULL.length; r++) for (int c = 0; c < 17; c++) {
            char p = SKULL[r].charAt(c);
            if (p == '.') continue;
            int col = p == 'G' ? GOLD : p == 'D' ? 0xFFB8860B : p == 'R' ? 0xFFE5383B : 0xFFF2D479;
            int x = cx - 17 * skull / 2 + c * skull;
            g.fill(x, y + r*skull, x + skull, y + r*skull + skull, col);
        }
        int ty = y + 16 * skull + 5;
        draw(g, cx, ty, text);
        word(g, CLIENT, cx, ty + 5 * text + 4, 2, 0xFFF5F0E0);
    }
    public static void galaxy(GuiGraphics g, int w, int h) {
        g.fill(0, 0, w, h, 0xFF050407);
        Random r = new Random(7);
        for (int i = 0; i < 260; i++) {
            int x = r.nextInt(w), y = r.nextInt(h);
            g.fill(x, y, x+1, y+1, (60 + r.nextInt(160)) << 24 | 0xFFFFFF);
        }
        ring(g, w, h, false);
        int px = w/2, py = h/2 - h/8, pr = h/9;
        for (int dy = -pr; dy <= pr; dy++) {
            int half = (int)Math.sqrt(pr*pr - dy*dy);
            g.fill(px - half, py + dy, px + half, py + dy + 1, 0xFF2A2418);
            g.fill(px - half, py + dy, px + half/3, py + dy + 1, 0xFF4A3E24);
        }
        ring(g, w, h, true);
    }
    private static void ring(GuiGraphics g, int w, int h, boolean front) {
        Random r = new Random(42);
        double time = System.currentTimeMillis() % 200000 / 200000.0 * Math.PI * 2;
        double cos = Math.cos(-0.5), sin = Math.sin(-0.5);
        for (int i = 0; i < 1400; i++) {
            double a = r.nextDouble() * Math.PI * 2 + time, rad = 0.45 + r.nextGaussian() * 0.06;
            int alpha = 70 + r.nextInt(185), size = r.nextInt(40) == 0 ? 2 : 1;
            if (Math.sin(a) > 0 != front) continue;
            double ex = Math.cos(a) * rad * w, ey = Math.sin(a) * rad * w * 0.17;
            int x = (int)(w/2 + ex*cos - ey*sin), y = (int)(h/2 - h/8 + ex*sin + ey*cos);
            int rgb = i % 5 == 0 ? 0xFFF4D0 : i % 3 == 0 ? 0xD9822B : 0xFFC300;
            g.fill(x, y, x+size, y+size, alpha << 24 | rgb);
        }
    }
}
