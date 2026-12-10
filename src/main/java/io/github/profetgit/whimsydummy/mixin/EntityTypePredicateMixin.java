package io.github.profetgit.whimsydummy.mixin;

import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A dummy pretending to be a monster passes for one, so Smite, Bane and Impaling add their damage. */
@Mixin(EntityTypePredicate.class)
public abstract class EntityTypePredicateMixin {
    @Inject(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z",
        at = @At("HEAD"), cancellable = true)
    private void whimsy_dummy$pretend(Entity entity, ServerLevel level, Vec3 position, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Dummy dummy && dummy.actsAs() != null
            && ((EntityTypePredicate) (Object) this).matches(dummy.actsAs().builtInRegistryHolder())) {
            cir.setReturnValue(true);
        }
    }
}
