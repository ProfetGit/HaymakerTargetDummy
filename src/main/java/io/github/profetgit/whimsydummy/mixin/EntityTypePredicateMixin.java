package io.github.profetgit.whimsydummy.mixin;

//? if >=26.1 {
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// A dummy pretending to be a monster passes for one, so Smite, Bane and Impaling add their damage.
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
//?} else if >=1.21 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// A dummy pretending to be a monster passes for one, so Smite, Bane and Impaling add their damage.
@Mixin(EntityPredicate.class)
public abstract class EntityTypePredicateMixin {
    @WrapOperation(method = "matches(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/EntityTypePredicate;matches(Lnet/minecraft/world/entity/EntityType;)Z"))
    private boolean whimsy_dummy$pretend(EntityTypePredicate predicate, EntityType<?> type, Operation<Boolean> original,
        ServerLevel level, Vec3 position, Entity entity) {
        return original.call(predicate, type) || entity instanceof Dummy dummy && dummy.actsAs() != null
            && original.call(predicate, dummy.actsAs());
    }
}
*///?}
//? if <1.21 {
/*import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

// 1.20.1 asks the mob type instead (Dummy#getMobType): nothing to hook
@Mixin(Entity.class)
public abstract class EntityTypePredicateMixin {
}
*///?}
