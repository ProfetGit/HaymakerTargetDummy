package io.github.profetgit.whimsydummy.entity;

import io.github.profetgit.whimsydummy.Sfx;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.tags.ItemTags;
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import io.github.profetgit.whimsydummy.net.EditPayload;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The dummy: stands where it is put, never dies, and tells everyone watching how hard it was hit. */
public final class Dummy extends LivingEntity {
    /** Self-test: sees every hit as it is sent. */
    public static Consumer<HitPayload> sentListener;
    /** Client: clears the damage tally of the dummy with this id. */
    public static IntConsumer tallyReset;

    private static final EntityDataAccessor<List<StuckArrow>> ARROWS =
        SynchedEntityData.defineId(Dummy.class, StuckArrow.SERIALIZER);
    /** This dummy's own choices, set in its editor; -1 = follow the viewer's setting. */
    private static final EntityDataAccessor<Byte> EYES = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> STYLE = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> GRIP = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> NUMBERS =
        SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TALLY =
        SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BOOLEAN);
    /** What it pretends to be, an index into {@link #ACTS_AS}. */
    private static final EntityDataAccessor<Byte> MONSTER = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.BYTE);
    /** Hanging: blocks from its feet up to the underside it hangs from; 0 = standing on its post. */
    private static final EntityDataAccessor<Float> DROP = SynchedEntityData.defineId(Dummy.class, EntityDataSerializers.FLOAT);
    public static final String[] MONSTERS = {"none", "undead", "arthropod", "water"};
    private static final EntityType<?>[] ACTS_AS = {null, EntityTypes.ZOMBIE, EntityTypes.SPIDER, EntityTypes.COD};
    public static final int GRIPS = 4, DEFAULT_GRIP = 3;
    /** Client: opens the editor for this dummy. */
    public static Consumer<Dummy> openEditor;

    /** Server: when each stuck arrow falls out, in the same order. */
    private final List<Long> arrowEnds = new ArrayList<>();
    /** Server: the item each stuck arrow gives back, in the same order; empty for one nobody may pick up. */
    private final List<ItemStack> quiver = new ArrayList<>();
    /** Server: arrows kept through a reload, which are no longer stuck and drop at its feet. */
    private final List<ItemStack> loose = new ArrayList<>();

    // No initialisers: LivingEntity's constructor already calls setHealth.
    private boolean counting, ticking;
    private float taken;
    private Entity critBy;
    private long critTime;

    public Dummy(EntityType<? extends Dummy> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return createLivingAttributes()
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ARROWS, List.of());
        entityData.define(EYES, (byte) -1);
        entityData.define(STYLE, (byte) -1);
        entityData.define(GRIP, (byte) DEFAULT_GRIP);
        entityData.define(NUMBERS, true);
        entityData.define(TALLY, false);
        entityData.define(MONSTER, (byte) 0);
        entityData.define(DROP, 0.0F);
    }

    public int eyes() {
        return this.entityData.get(EYES);
    }

    public int style() {
        return this.entityData.get(STYLE);
    }

    public int grip() {
        return Math.clamp((int) this.entityData.get(GRIP), 0, GRIPS - 1);
    }

    public boolean showsNumbers() {
        return this.entityData.get(NUMBERS);
    }

    public boolean showsTally() {
        return this.entityData.get(TALLY);
    }

    public float drop() {
        return this.entityData.get(DROP);
    }

    public void hang(float drop) {
        this.entityData.set(DROP, drop);
        this.setNoGravity(drop > 0);
    }

    /** Falls back onto its post once what it hangs from is gone. */
    private void checkRope() {
        if (drop() <= 0) return;
        BlockPos above = BlockPos.containing(this.getX(), this.getY() + drop() + 0.01, this.getZ());
        if (this.level().getBlockState(above).getCollisionShape(this.level(), above).isEmpty()) hang(0);
    }

    public int monster() {
        return Math.clamp((int) this.entityData.get(MONSTER), 0, MONSTERS.length - 1);
    }

    /** The mob it stands in for when an enchantment asks what it is hitting; null = just a dummy. */
    public EntityType<?> actsAs() {
        return ACTS_AS[monster()];
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return monster() == 1;
    }

    /** What the mob it pretends to be is immune to. */
    private boolean shrugsOff(MobEffectInstance effect) {
        return monster() > 0 && monster() < 3 && effect.is(MobEffects.POISON)
            || monster() == 1 && effect.is(MobEffects.REGENERATION);
    }

    //? if >=26.4 {
    /*@Override
    public boolean addEffect(MobEffectInstance effect, Entity source) {
        return !shrugsOff(effect) && super.addEffect(effect, source);
    }

    @Override
    public void forceAddEffect(MobEffectInstance effect, Entity source) {
        if (!shrugsOff(effect)) super.forceAddEffect(effect, source);
    }
    *///?} else {
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !shrugsOff(effect) && super.canBeAffected(effect);
    }
    //?}

    /** Server: one change asked for in the editor, if this player may make it. */
    public void edit(Player player, EditPayload.Field field, int value) {
        if (this.isRemoved() || player.isSpectator() || !player.mayBuild() || player.distanceToSqr(this) > 64) return;
        switch (field) {
            case EYES -> this.entityData.set(EYES, (byte) Math.clamp(value, -1, Config.EYES.size() - 1));
            case STYLE -> this.entityData.set(STYLE, (byte) Math.clamp(value, -1, Config.REACTIONS.size() - 1));
            case GRIP -> this.entityData.set(GRIP, (byte) Math.clamp(value, 0, GRIPS - 1));
            case NUMBERS -> this.entityData.set(NUMBERS, value != 0);
            case TALLY -> this.entityData.set(TALLY, value != 0);
            case PICK_UP -> pickUp(player);
            case MONSTER -> {
                this.entityData.set(MONSTER, (byte) Math.clamp(value, 0, MONSTERS.length - 1));
                this.removeAllEffects();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("Eyes", this.entityData.get(EYES));
        output.putByte("Style", this.entityData.get(STYLE));
        output.putByte("Grip", this.entityData.get(GRIP));
        output.putBoolean("Numbers", showsNumbers());
        output.putBoolean("ShowTally", showsTally());
        output.putByte("Monster", this.entityData.get(MONSTER));
        output.putFloat("Drop", drop());
        var kept = output.list("Quiver", ItemStack.CODEC);
        this.loose.forEach(kept::add);
        for (ItemStack arrow : this.quiver) if (!arrow.isEmpty()) kept.add(arrow);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(EYES, input.getByteOr("Eyes", (byte) -1));
        this.entityData.set(STYLE, input.getByteOr("Style", (byte) -1));
        this.entityData.set(GRIP, input.getByteOr("Grip", (byte) DEFAULT_GRIP));
        this.entityData.set(NUMBERS, input.getBooleanOr("Numbers", true));
        this.entityData.set(TALLY, input.getBooleanOr("ShowTally", false));
        this.entityData.set(MONSTER, input.getByteOr("Monster", (byte) 0));
        this.entityData.set(DROP, input.getFloatOr("Drop", 0.0F));
        this.loose.clear();
        for (ItemStack arrow : input.listOrEmpty("Quiver", ItemStack.CODEC)) this.loose.add(arrow);
    }

    /** The arrows stuck in it, oldest first. */
    public List<StuckArrow> arrows() {
        return this.entityData.get(ARROWS);
    }

    private void stick(ServerLevel level, AbstractArrow arrow) {
        if (arrow.getPierceLevel() > 0 || !(arrow instanceof Arrow || arrow instanceof SpectralArrow)) return;
        Vec3 flight = arrow.getDeltaMovement();
        if (flight.lengthSqr() < 1.0E-6) return;
        double turn = this.getYRot() * Mth.DEG_TO_RAD - Math.PI;
        StuckArrow.Kind kind = arrow instanceof SpectralArrow ? StuckArrow.Kind.SPECTRAL
            : ((Arrow) arrow).getColor() != -1 ? StuckArrow.Kind.TIPPED : StuckArrow.Kind.PLAIN;
        List<StuckArrow> list = new ArrayList<>(arrows());
        list.add(new StuckArrow(arrow.position().subtract(this.position()).yRot((float) turn),
            flight.normalize().yRot((float) turn), kind));
        this.arrowEnds.add(level.getGameTime() + Math.round(Tune.get(Tune.ARROW_LIFE) * 20));
        this.quiver.add(arrow.pickup == AbstractArrow.Pickup.ALLOWED
            ? arrow.getPickupItemStackOrigin().copyWithCount(1) : ItemStack.EMPTY);
        while (list.size() > (int) Tune.get(Tune.ARROW_MAX)) {
            list.removeFirst();
            this.arrowEnds.removeFirst();
            fallOut(level, this.quiver.removeFirst());
        }
        this.entityData.set(ARROWS, List.copyOf(list));
    }

    private void dropArrows() {
        long now = this.level().getGameTime();
        if (this.arrowEnds.isEmpty() || this.arrowEnds.getFirst() > now) return;
        List<StuckArrow> list = new ArrayList<>(arrows());
        while (!this.arrowEnds.isEmpty() && this.arrowEnds.getFirst() <= now) {
            this.arrowEnds.removeFirst();
            list.removeFirst();
            fallOut((ServerLevel) this.level(), this.quiver.removeFirst());
        }
        this.entityData.set(ARROWS, List.copyOf(list));
    }

    private void fallOut(ServerLevel level, ItemStack arrow) {
        if (!arrow.isEmpty()) this.spawnAtLocation(level, arrow);
    }

    /** Every arrow that can be had back, and none left stuck. */
    private List<ItemStack> pullArrows() {
        List<ItemStack> out = new ArrayList<>(this.loose);
        for (ItemStack arrow : this.quiver) if (!arrow.isEmpty()) out.add(arrow);
        this.loose.clear();
        this.quiver.clear();
        this.arrowEnds.clear();
        this.entityData.set(ARROWS, List.of());
        return out;
    }

    /** The player's attack on this dummy this tick is a critical hit. */
    public void markCrit(Entity attacker) {
        this.critBy = attacker;
        this.critTime = this.level().getGameTime();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean hurt = super.hurtServer(level, source, damage);
        if (!Config.get().iframes) this.damageCooldownTime = 0;
        if (hurt && source.getDirectEntity() instanceof AbstractArrow arrow) stick(level, arrow);
        return hurt;
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float damage) {
        float absorption = this.getAbsorptionAmount();
        this.taken = 0;
        this.counting = true;
        try {
            super.actuallyHurt(level, source, damage);
        } finally {
            this.counting = false;
        }
        float dealt = this.taken + absorption - this.getAbsorptionAmount();
        if (dealt > 0) report(level, source, dealt);
        this.critBy = null;
    }

    /** While a hit is being applied the loss is only counted, so even a hit past the health pool reports in full. */
    @Override
    public void setHealth(float health) {
        if (this.counting) {
            this.taken += this.getHealth() - health;
            return;
        }
        super.setHealth(health);
    }

    private void report(ServerLevel level, DamageSource source, float amount) {
        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        boolean crit = direct instanceof AbstractArrow arrow && arrow.isCritArrow()
            || direct != null && direct == this.critBy && this.critTime == level.getGameTime();
        Vec3 pos = hitPosition(source);
        Impact impact = impact(source, pos);
        HitPayload hit = new HitPayload(this.getId(), amount, kind(source), crit,
            attacker != null ? attacker.getId() : -1, pos, impact.point, impact.push,
            weapon(source));
        if (sentListener != null) sentListener.accept(hit);
        if (attacker != null || direct != null) signal(level, amount, direct instanceof AbstractArrow ? 20 : 8);
        for (ServerPlayer player : PlayerLookup.tracking(this)) ServerPlayNetworking.send(player, hit);
    }

    /** A target block under its feet gives off a signal that grows with the hit, as if an arrow had struck it. */
    private void signal(ServerLevel level, float amount, int ticks) {
        BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.5, this.getZ());
        BlockState state = level.getBlockState(below);
        if (!state.is(Blocks.TARGET) || level.getBlockTicks().hasScheduledTick(below, state.getBlock())) return;
        int power = (int) Math.min(15, Math.ceil(amount / 2.0));
        level.setBlockAndUpdate(below, state.setValue(BlockStateProperties.POWER, power));
        level.scheduleTick(below, state.getBlock(), ticks);
    }

    private HitPayload.Kind kind(DamageSource source) {
        // poison and wither tick with nobody behind them
        if (source.is(DamageTypes.WITHER) || source.is(DamageTypes.MAGIC) && source.getEntity() == null
            && this.hasEffect(MobEffects.POISON)) {
            return HitPayload.Kind.POISON;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return HitPayload.Kind.PROJECTILE;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return HitPayload.Kind.EXPLOSION;
        if (source.is(DamageTypeTags.IS_FIRE)) return HitPayload.Kind.FIRE;
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
            return HitPayload.Kind.MAGIC;
        }
        return source.getDirectEntity() != null ? HitPayload.Kind.HIT : HitPayload.Kind.OTHER;
    }

    private static HitPayload.Weapon weapon(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof ThrownTrident) return HitPayload.Weapon.SPEAR;
        if (!(direct instanceof LivingEntity attacker)) return HitPayload.Weapon.NONE;
        ItemStack held = attacker.getMainHandItem();
        if (held.isEmpty()) return HitPayload.Weapon.FIST;
        if (held.is(Items.MACE)) return HitPayload.Weapon.MACE;
        if (held.is(Items.TRIDENT) || held.is(ItemTags.SPEARS)) return HitPayload.Weapon.SPEAR;
        if (held.is(ItemTags.SWORDS)) return HitPayload.Weapon.SWORD;
        if (held.is(ItemTags.AXES)) return HitPayload.Weapon.AXE;
        if (held.is(ItemTags.PICKAXES)) return HitPayload.Weapon.PICKAXE;
        if (held.is(ItemTags.SHOVELS)) return HitPayload.Weapon.SHOVEL;
        if (held.is(ItemTags.HOES)) return HitPayload.Weapon.HOE;
        return HitPayload.Weapon.NONE;
    }

    /** Where the number pops: a projectile's impact, else chest height on the side the damage came from. */
    private Vec3 hitPosition(DamageSource source) {
        if (source.getDirectEntity() instanceof Projectile projectile) {
            Vec3 from = projectile.position();
            return this.getBoundingBox().clip(from, from.add(projectile.getDeltaMovement().scale(3))).orElse(from);
        }
        Vec3 from = source.getSourcePosition();
        Vec3 to = from == null ? Vec3.ZERO : new Vec3(from.x - this.getX(), 0, from.z - this.getZ());
        if (to.lengthSqr() < 1.0E-4) to = Vec3.directionFromRotation(0, this.getYRot());
        return this.position().add(to.normalize().scale(0.55)).add(0, 1.15, 0);
    }

    private record Impact(Vec3 point, Vec3 push) {}

    /** Where the blow landed and which way it pushes (horizontal), for the reaction. */
    private Impact impact(DamageSource source, Vec3 pos) {
        Entity direct = source.getDirectEntity();
        Vec3 chest = this.position().add(0, 0.85, 0);
        if (direct instanceof Projectile projectile) {
            Vec3 push = flat(projectile.getDeltaMovement());
            if (push != null) return new Impact(pos, push);
        }
        if (direct instanceof LivingEntity attacker) {
            Vec3 eye = attacker.getEyePosition();
            Vec3 aim = this.getBoundingBox().inflate(0.1).clip(eye, eye.add(attacker.getLookAngle().scale(8))).orElse(null);
            Vec3 push = flat(attacker.getLookAngle());
            if (aim != null && push != null) return new Impact(aim, push);
        }
        Vec3 from = source.getSourcePosition();
        Vec3 push = from == null ? null : flat(this.position().subtract(from));
        return new Impact(chest, push != null ? push : Vec3.directionFromRotation(0, this.getYRot()).scale(-1));
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 flat = new Vec3(v.x, 0, v.z);
        return flat.lengthSqr() < 1.0E-4 ? null : flat.normalize();
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
            || source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypes.IN_FIRE)
            || source.is(DamageTypes.CAMPFIRE) || source.is(DamageTypes.LAVA) || source.is(DamageTypes.HOT_FLOOR)
            || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.CRAMMING)
            || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.FLY_INTO_WALL)
            || super.isInvulnerableTo(level, source);
    }

    @Override
    public void tick() {
        this.ticking = true;
        try {
            super.tick();
        } finally {
            this.ticking = false;
        }
        if (!this.level().isClientSide()) {
            dropArrows();
            this.loose.forEach(arrow -> fallOut((ServerLevel) this.level(), arrow));
            this.loose.clear();
            checkRope();
        }
    }

    /** Blocks light the dummy from inside its own tick and are ignored; a weapon lights it from the attacker's. */
    @Override
    public void setRemainingFireTicks(int ticks) {
        if (this.ticking && ticks > 0 && ticks > this.getRemainingFireTicks()) return;
        super.setRemainingFireTicks(ticks);
    }

    @Override
    protected int decreaseAirSupply(int currentSupply) {
        return currentSupply;
    }

    @Override
    public void kill(ServerLevel level) {
        for (EquipmentSlot slot : UNDRESS) {
            ItemStack worn = this.getItemBySlot(slot);
            if (!worn.isEmpty()) this.spawnAtLocation(level, worn.copy());
            this.setItemSlot(slot, ItemStack.EMPTY);
        }
        pullArrows().forEach(arrow -> fallOut(level, arrow));
        this.discard();
    }

    @Override
    protected void onBelowWorld() {
        this.discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator() || !player.mayBuild() || this.isRemoved()) {
            return super.interact(player, hand, location);
        }
        ItemStack held = player.getMainHandItem();
        if (player.isSecondaryUseActive()) {
            if (held.is(Items.STICK)) {
                if (this.level().isClientSide() && tallyReset != null) tallyReset.accept(this.getId());
                return InteractionResult.SUCCESS;
            }
            if (!held.isEmpty()) return super.interact(player, hand, location);
            if (this.level().isClientSide() && openEditor != null) openEditor.accept(this);
            return InteractionResult.SUCCESS;
        }
        if (held.is(Items.NAME_TAG)) return super.interact(player, hand, location);
        if (held.isEmpty()) {
            // the arrows come out first, then what it holds
            if (!arrows().isEmpty()) {
                if (!this.level().isClientSide()) {
                    pullArrows().forEach(arrow -> give(player, arrow));
                    this.playSound(SoundEvents.ITEM_PICKUP, 0.6F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
            return undress(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        // no armour on a dummy; failing here also stops the click from putting it on the player
        if (isArmour(held)) return InteractionResult.FAIL;
        dress(player, held);
        return InteractionResult.SUCCESS;
    }

    /** The order an empty hand takes things off in. */
    private static final EquipmentSlot[] UNDRESS = {EquipmentSlot.MAINHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS,
        EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    private static boolean isArmour(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    /** Dispensers can't put armour on it either. */
    @Override
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND;
    }

    private void dress(Player player, ItemStack held) {
        EquipmentSlot slot = EquipmentSlot.MAINHAND;
        if (this.level().isClientSide()) return;
        ItemStack old = this.getItemBySlot(slot).copy();
        ItemStack worn = held.copyWithCount(1);
        if (!player.hasInfiniteMaterials()) held.shrink(1);
        this.setItemSlot(slot, worn);
        if (!old.isEmpty()) {
            if (player.getMainHandItem().isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, old);
            else give(player, old);
        }
        this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 1.0F, 1.0F);
    }

    private boolean undress(Player player) {
        for (EquipmentSlot slot : UNDRESS) {
            ItemStack worn = this.getItemBySlot(slot);
            if (worn.isEmpty()) continue;
            if (!this.level().isClientSide()) {
                this.setItemSlot(slot, ItemStack.EMPTY);
                give(player, worn.copy());
                this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 1.0F, 0.8F);
            }
            return true;
        }
        return false;
    }

    private void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack) && this.level() instanceof ServerLevel level) this.spawnAtLocation(level, stack);
    }

    public void pickUp(Player player) {
        if (!(this.level() instanceof ServerLevel level)) return;
        for (EquipmentSlot slot : UNDRESS) {
            ItemStack worn = this.getItemBySlot(slot);
            if (!worn.isEmpty()) give(player, worn.copy());
            this.setItemSlot(slot, ItemStack.EMPTY);
        }
        pullArrows().forEach(arrow -> give(player, arrow));
        if (!player.hasInfiniteMaterials()) give(player, getPickResult());
        this.playSound(Sfx.GRASS_PLACE, 1.0F, 0.8F);
        this.discard();
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = new ItemStack(WhimsyDummy.DUMMY_ITEM);
        if (this.hasCustomName()) stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        return stack;
    }

    /** Silent: each client plays the sounds of its own reaction style. */
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    protected void tickHeadTurn(float yBodyRotT) {
        this.yBodyRotO = this.yRotO;
        this.yBodyRot = this.getYRot();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public void knockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect) {
    }
}
