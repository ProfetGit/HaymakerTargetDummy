package io.github.profetgit.whimsydummy.mixin;

//? if >=26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
//?} else {
/*import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// vanilla's own crit conditions, read before the swing resets the attack strength
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void whimsy_dummy$crit(Entity target, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (target instanceof Dummy dummy && self.getAttackStrengthScale(0.5F) > 0.9F && self.fallDistance > 0.0F
            && !self.onGround() && !self.onClimbable() && !self.isInWater() && !self.hasEffect(MobEffects.BLINDNESS)
            && !self.isPassenger() && !self.isSprinting()) {
            dummy.markCrit(self);
        }
    }
}
*///?}
