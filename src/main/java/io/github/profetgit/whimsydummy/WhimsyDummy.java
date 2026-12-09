package io.github.profetgit.whimsydummy;

import io.github.profetgit.whimsydummy.entity.Dummy;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry. */
public final class WhimsyDummy implements ModInitializer {
    public static final String ID = "whimsy_dummy";
    public static final Logger LOG = LoggerFactory.getLogger("Whimsy Dummy");
    public static EntityType<Dummy> DUMMY;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id("dummy"));
        DUMMY = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.<Dummy>of(Dummy::new, MobCategory.MISC)
                .noLootTable()
                .sized(0.8F, 2.1F)
                .clientTrackingRange(4)
                .build(key));
        FabricDefaultAttributeRegistry.register(DUMMY, LivingEntity.createLivingAttributes());
        LOG.info("Whimsy Dummy loaded");
    }
}
