package io.github.profetgit.whimsydummy.entity;

import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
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

    private static final EntityDataAccessor<List<StuckArrow>> ARROWS =
        SynchedEntityData.defineId(Dummy.class, StuckArrow.SERIALIZER);
    /** Server: when each stuck arrow falls out, in the same order. */
    private final List<Long> arrowEnds = new ArrayList<>();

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
        while (list.size() > (int) Tune.get(Tune.ARROW_MAX)) {
            list.removeFirst();
            this.arrowEnds.removeFirst();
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
        }
        this.entityData.set(ARROWS, List.copyOf(list));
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
            attacker != null ? attacker.getId() : -1, pos, impact.point, impact.push);
        if (sentListener != null) sentListener.accept(hit);
        for (ServerPlayer player : PlayerLookup.tracking(this)) ServerPlayNetworking.send(player, hit);
    }

    private static HitPayload.Kind kind(DamageSource source) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return HitPayload.Kind.PROJECTILE;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return HitPayload.Kind.EXPLOSION;
        if (source.is(DamageTypeTags.IS_FIRE)) return HitPayload.Kind.FIRE;
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageTypes.WITHER)) {
            return HitPayload.Kind.MAGIC;
        }
        return source.getDirectEntity() != null ? HitPayload.Kind.HIT : HitPayload.Kind.OTHER;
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
        if (!this.level().isClientSide()) dropArrows();
    }

    /** Blocks light the dummy from inside its own tick and are ignored; a weapon lights it from the attacker's. */
    @Override
    public void setRemainingFireTicks(int ticks) {
        if (this.ticking && ticks > 0 && ticks > this.getRemainingFireTicks()) return;
        super.setRemainingFireTicks(ticks);
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected int decreaseAirSupply(int currentSupply) {
        return currentSupply;
    }

    @Override
    public void kill(ServerLevel level) {
        this.discard();
    }

    @Override
    protected void onBelowWorld() {
        this.discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()
            || player.isSpectator() || !player.mayBuild()) {
            return super.interact(player, hand, location);
        }
        if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
            if (!player.hasInfiniteMaterials()) {
                ItemStack stack = getPickResult();
                if (!player.getInventory().add(stack)) this.spawnAtLocation(level, stack);
            }
            this.playSound(SoundEvents.GRASS_PLACE, 1.0F, 0.8F);
            this.discard();
        }
        return InteractionResult.SUCCESS;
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
