package io.github.profetgit.whimsydummy.mixin;

//? if >=26.1 {
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hitting a dummy never wears the weapon. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$noWear(LivingEntity mob, LivingEntity attacker, CallbackInfoReturnable<Boolean> cir) {
        if (mob instanceof Dummy) cir.setReturnValue(false);
    }
}
//?} else if >=1.21 {
/*import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Hitting a dummy never wears the weapon
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$noWear(LivingEntity mob, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (mob instanceof Dummy) cir.setReturnValue(false);
    }
}
*///?} else {
/*import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Hitting a dummy never wears the weapon
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$noWear(LivingEntity mob, Player player, CallbackInfo ci) {
        if (mob instanceof Dummy) ci.cancel();
    }
}
*///?}
