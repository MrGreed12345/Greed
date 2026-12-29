package greed;
import net.minecraft.client.gui.GuiGraphics;
public class Logo {
    private static final int[][] L = {{15,16,23,17,15},{30,17,30,20,18},{31,16,30,16,31},{31,16,30,16,31},{30,17,17,17,30}};
    public static void draw(GuiGraphics g, int cx, int y, int s) {
        int x = cx - 29 * s / 2;
        for (int[] letter : L) {
            for (int r = 0; r < 5; r++) for (int col = 0; col < 5; col++)
                if ((letter[r] & (16 >> col)) != 0) g.fill(x+col*s, y+r*s, x+col*s+s-1, y+r*s+s-1, Config.accentColor());
            x += 6 * s;
        }
    }
}
