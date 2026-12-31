package greed.mixin;
import greed.Config;
import greed.Hooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(FogRenderer.class)
public class FogMixin {
    // never change fog that limits what you may see: water, lava, powder snow, blindness, darkness
    private static boolean plainAir() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.gameRenderer.getMainCamera().getFluidInCamera() == FogType.NONE
            && !mc.player.hasEffect(MobEffects.BLINDNESS) && !mc.player.hasEffect(MobEffects.DARKNESS);
    }
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float envEnd(float v) { Hooks.ran("Fog"); return plainAir() ? (float)(v * Config.c.fog) : v; }
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float distEnd(float v) { return plainAir() ? (float)(v * Config.c.fog) : v; }
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true)
    private Vector4f color(Vector4f v) {
        if (Config.c.sky == 0 || !plainAir()) return v;
        int s = Config.c.skyColor();
        return new Vector4f((s >> 16 & 255)/255f, (s >> 8 & 255)/255f, (s & 255)/255f, v.w);
    }
}
