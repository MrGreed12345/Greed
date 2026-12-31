package greed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
public class Boost {
    private static <T extends Enum<T>> void pick(OptionInstance<T> o, boolean last) {
        T[] v = o.get().getDeclaringClass().getEnumConstants();
        o.set(v[last ? v.length - 1 : 0]);
    }
    private static Runnable undo;
    public static String label() { return undo == null ? "Apply" : "Undo"; }
    public static void apply() {
        Options o = Minecraft.getInstance().options;
        if (undo != null) { undo.run(); undo = null; o.save(); return; }
        var p = o.particles().get(); var cl = o.cloudStatus().get(); var sh = o.entityShadows().get(); var bl = o.biomeBlendRadius().get();
        var ed = o.entityDistanceScaling().get(); var rd = o.renderDistance().get(); var vs = o.enableVsync().get();
        undo = () -> { o.particles().set(p); o.cloudStatus().set(cl); o.entityShadows().set(sh); o.biomeBlendRadius().set(bl); o.entityDistanceScaling().set(ed); o.renderDistance().set(rd); o.enableVsync().set(vs); };
        pick(o.particles(), true);
        pick(o.cloudStatus(), false);
        o.entityShadows().set(false);
        o.biomeBlendRadius().set(0);
        o.entityDistanceScaling().set(0.75);
        o.renderDistance().set(Math.min(o.renderDistance().get(), 8));
        o.enableVsync().set(false);
        o.save();
    }
}
