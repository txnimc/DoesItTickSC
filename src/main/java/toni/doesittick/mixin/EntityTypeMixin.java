package toni.doesittick.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import toni.doesittick.api.Tickable;
import toni.doesittick.foundation.config.AllConfigs;

@Mixin(EntityType.class)
public class EntityTypeMixin implements Tickable.EntityType {
    @Shadow @Final private Holder.Reference<EntityType<?>> builtInRegistryHolder;
    @Unique private Boolean doespotatotick$shouldAlwaysTick = null;
    @Unique private Boolean doespotatotick$shouldAlwaysTickInRaid = null;

    @Override
    public Boolean doespotatotick$shouldAlwaysTick() {
        if (doespotatotick$shouldAlwaysTick == null) {
            var id = builtInRegistryHolder.key().identifier();
            doespotatotick$shouldAlwaysTick = toni.doesittick.DoesItTick.alwaysTicks(id.getNamespace(), id.toString()) ||
                AllConfigs.common().entitiesWhitelist.get().contains(id.toString()) ||
                    AllConfigs.common().entitiesModIdWhitelist.get().contains(id.getNamespace());
        }

        return this.doespotatotick$shouldAlwaysTick;
    }

    @Override
    public Boolean doespotatotick$shouldAlwaysTickInRaid() {
        if (doespotatotick$shouldAlwaysTickInRaid == null) {
            var id = builtInRegistryHolder.key().identifier();
            doespotatotick$shouldAlwaysTickInRaid =
                AllConfigs.common().raidEntitiesWhitelist.get().contains(id.toString()) ||
                    AllConfigs.common().raidEntitiesModIdWhitelist.get().contains(id.getNamespace());
        }

        return this.doespotatotick$shouldAlwaysTickInRaid;
    }
}
