package io.github.profetgit.whimsydummy.mixin;

//? if >=1.21 {
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Armour on a dummy never hits back (thorns). */
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = "doPostAttack(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;Lnet/minecraft/world/item/enchantment/EnchantmentTarget;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)V",
        at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$noThorns(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item,
        EnchantmentTarget forTarget, Entity victim, DamageSource source, CallbackInfo ci) {
        if (forTarget == EnchantmentTarget.VICTIM && victim instanceof Dummy) ci.cancel();
    }
}
//?} else {
/*import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.ThornsEnchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Armour on a dummy never hits back
@Mixin(ThornsEnchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = "doPostHurt", at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$noThorns(LivingEntity user, Entity attacker, int level, CallbackInfo ci) {
        if (user instanceof Dummy) ci.cancel();
    }
}
*///?}
