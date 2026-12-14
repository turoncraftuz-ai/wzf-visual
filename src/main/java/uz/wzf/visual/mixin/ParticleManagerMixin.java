package uz.wzf.visual.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uz.wzf.visual.config.WzfConfig;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    private int wzf$tickThrottle = 0;

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void wzf$limitParticles(Particle particle, CallbackInfo ci) {
        WzfConfig cfg = WzfConfig.get();
        if (cfg.fpsBoostEnabled && cfg.limitParticles) {
            wzf$tickThrottle++;
            if ((wzf$tickThrottle & 1) == 0) {
                ci.cancel();
            }
        }
    }
}
