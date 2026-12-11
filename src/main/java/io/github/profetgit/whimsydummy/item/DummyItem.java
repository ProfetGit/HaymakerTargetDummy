package io.github.profetgit.whimsydummy.item;

import io.github.profetgit.whimsydummy.Sfx;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
//? if >=26.1 {
import net.minecraft.world.entity.EntitySpawnReason;
//?} else {
/*import net.minecraft.world.entity.MobSpawnType;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Stands a dummy on the clicked block face, facing the player. */
public final class DummyItem extends Item {
    public DummyItem(Properties properties) {
        super(properties);
    }

    private static final float[] HANG = {2.75F, 2.35F};

//? if <1.21 {
/*    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<net.minecraft.network.chat.Component> lines,
        net.minecraft.world.item.TooltipFlag flag) {
        for (String key : new String[] {"place", "dress", "pickup"}) lines.add(WhimsyDummy.lore(key));
    }
*///?}

    private static boolean free(Level level, Vec3 at) {
        AABB box = WhimsyDummy.DUMMY.getDimensions().makeBoundingBox(at.x, at.y, at.z);
        return level.noCollision(null, box) && level.getEntities(null, box).isEmpty();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        boolean under = context.getClickedFace() == Direction.DOWN;
        Level level = context.getLevel();
        BlockPos pos = new BlockPlaceContext(context).getClickedPos();
        ItemStack stack = context.getItemInHand();
        Vec3 at = Vec3.atBottomCenterOf(pos);
        float drop = 0;
        if (under) {
            // as long a rope as there is room for
            for (float rope : HANG) {
                Vec3 low = new Vec3(at.x, context.getClickLocation().y - rope, at.z);
                if (free(level, low)) {
                    drop = rope;
                    at = low;
                    break;
                }
            }
            if (drop == 0) return InteractionResult.FAIL;
        } else if (!free(level, at)) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            Dummy dummy = WhimsyDummy.DUMMY.create(server,
//? if <1.21
                /*null,*/
                EntityType.createDefaultStackConfig(server, stack, context.getPlayer()),
//? if >=26.1 {
                pos, EntitySpawnReason.SPAWN_ITEM_USE, true, true);
//?} else {
/*                pos, MobSpawnType.SPAWN_EGG, true, true);
*///?}
            if (dummy == null) return InteractionResult.FAIL;
            float yaw = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180.0F) + 11.25F) / 22.5F) * 22.5F;
//? if >=26.1 {
            dummy.snapTo(at.x, under ? at.y : dummy.getY(), at.z, yaw, 0.0F);
//?} else {
/*            dummy.moveTo(at.x, under ? at.y : dummy.getY(), at.z, yaw, 0.0F);
*///?}
            dummy.hang(drop);
            server.addFreshEntityWithPassengers(dummy);
            level.playSound(null, dummy.getX(), dummy.getY(), dummy.getZ(), Sfx.GRASS_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
            dummy.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
        }
//? if >=1.21 {
        stack.consume(1, context.getPlayer());
//?} else {
/*        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) stack.shrink(1);
*///?}
        return InteractionResult.SUCCESS;
    }
}
