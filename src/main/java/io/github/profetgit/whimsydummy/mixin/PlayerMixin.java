package io.github.profetgit.whimsydummy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whether a melee hit is critical is a local in {@code attack}; the dummy needs it for its number. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean whimsy_dummy$crit(Player self, Entity target, Operation<Boolean> original) {
        boolean crit = original.call(self, target);
        if (crit && target instanceof Dummy dummy) dummy.markCrit(self);
        return crit;
    }
}
