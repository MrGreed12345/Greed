package greed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
public class Boost {
    private static <T extends Enum<T>> void pick(OptionInstance<T> o, boolean last) {
        T[] v = o.get().getDeclaringClass().getEnumConstants();
        o.set(v[last ? v.length - 1 : 0]);
    }
    public static void apply() {
        Options o = Minecraft.getInstance().options;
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
