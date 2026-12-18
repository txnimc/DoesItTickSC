package toni.doesittick.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.doesittick.DoesItTick;
import toni.doesittick.api.Tickable;
import toni.doesittick.foundation.config.AllConfigs;

import java.util.function.Consumer;

@Mixin(value = Level.class, priority = 2000)
public abstract class LevelMixin implements Tickable.Level {
    @Unique private Boolean doespotatotick$isInOptimizableDimension = null;

    @Override
    public boolean doespotatotick$isInOptimizableDimension() {
        if (doespotatotick$isInOptimizableDimension == null) {
            var dimension = ((Level) (Object) this).dimension();
            doespotatotick$isInOptimizableDimension = dimension != null
                && AllConfigs.common().dimensionWhitelist.get().contains(dimension.identifier().toString());
        }

        return this.doespotatotick$isInOptimizableDimension;
    }

    @Inject(method = "guardEntityTick", at = @At("HEAD"), cancellable = true)
    private void doespotatotick$optimizeEntitiesTick(Consumer<Entity> consumerEntity, Entity entity, CallbackInfo ci) {
        boolean tickable = DoesItTick.isTickable(entity);
        if (AllConfigs.common().debugLogging.get())
            toni.doesittick.DebugLog.record(entity, tickable);

        if (!tickable) {
            DoesItTick.whileFrozen(entity);
            ci.cancel();
        }
    }
}
