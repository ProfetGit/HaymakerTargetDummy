package io.github.profetgit.whimsydummy.client;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.react.Chip;
import io.github.profetgit.whimsydummy.client.react.DummyPose;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.DoubleBinaryOperator;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.SpectralArrowRenderer;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The one place that names vanilla's entity render classes, so a port's changes land here. */
public final class DummyRenderer extends LivingEntityRenderer<Dummy, DummyRenderState, DummyModel> {
    private static final Identifier STITCHES = WhimsyDummy.id("textures/entity/dummy.png");
    private static final Identifier X_EYES = WhimsyDummy.id("textures/entity/dummy_x.png");
    private static final Identifier LIDS = WhimsyDummy.id("textures/entity/dummy_lids.png");
    private static final Identifier STRAW = WhimsyDummy.id("textures/entity/straw_chip.png");

    private static final Identifier ROPE = Identifier.withDefaultNamespace("textures/block/brown_wool.png");

    private final DummyModel rest;
    private final ItemModelResolver items;
    private final Map<StuckArrow, ArrowPlacer.Placement> placements = new HashMap<>();

    public DummyRenderer(EntityRendererProvider.Context context) {
        super(context, new DummyModel(context.bakeLayer(DummyModel.LAYER)), 0.5F);
        this.rest = new DummyModel(context.bakeLayer(DummyModel.LAYER));
        this.items = context.getItemModelResolver();
        this.addLayer(new HeldItemLayer(this));
        this.addLayer(new Fray(this));
        this.addLayer(new Rope(this));
        this.addLayer(new Arrows(this, new ArrowModel(context.bakeLayer(ModelLayers.ARROW))));
    }

    /** Where a stuck arrow sits on the model; the same for every dummy, so worked out once. */
    public ArrowPlacer.Placement placement(StuckArrow arrow) {
        if (this.placements.size() > 256) this.placements.clear();
        return this.placements.computeIfAbsent(arrow, a -> ArrowPlacer.place(this.rest.root(), a));
    }

    @Override
    public Identifier getTextureLocation(DummyRenderState state) {
        if (state.moving && state.react.get(DummyPose.DIZZY) > 0.5F) {
            return state.eyes.equals("x") ? STITCHES : X_EYES;
        }
        return texture(state.eyes);
    }

    /** The chosen face, read every frame so the setting applies at once. */
    static Identifier texture() {
        return texture(Config.get().eyes);
    }

    static Identifier texture(String eyes) {
        return switch (eyes) {
            case "x" -> X_EYES;
            case "lids" -> LIDS;
            default -> STITCHES;
        };
    }

    @Override
    public DummyRenderState createRenderState() {
        return new DummyRenderState();
    }

    @Override
    public void extractRenderState(Dummy entity, DummyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Reaction reaction = Reaction.of(entity);
        double now = Reaction.time(state.ageInTicks);
        state.moving = reaction.pose(now, state.react);
        state.chips = reaction.pieces(now);
        state.arrows = entity.arrows();
        state.wear = reaction.wear(now);
        state.seed = entity.getId();
        state.ground = state.wear > 0 ? Reaction.ground(entity) : null;
        state.drop = entity.drop();
        float[] swing = reaction.swing(now);
        state.swingX = swing[0];
        state.swingZ = swing[1];
        state.eyes = entity.eyes() < 0 ? Config.get().eyes : Config.EYES.get(entity.eyes());
        state.grip = entity.grip();
        ItemStack held = entity.getMainHandItem();
        state.kind = held.is(Items.SHIELD) ? DummyRenderState.Held.SHIELD
            : held.is(Items.BOW) ? DummyRenderState.Held.BOW
            : held.is(Items.CROSSBOW) ? DummyRenderState.Held.CROSSBOW
            : held.is(net.minecraft.tags.ItemTags.AXES) || held.is(net.minecraft.tags.ItemTags.HOES) ? DummyRenderState.Held.TURNED : DummyRenderState.Held.TOOL;
        this.items.updateForLiving(state.hand, entity.getMainHandItem(), ItemDisplayContext.FIXED, entity);
    }

    @Override
    public void submit(DummyRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (state.wear > 0) pile(state, poseStack, collector);
        if (state.chips.isEmpty()) return;
        List<Reaction.Piece> chips = state.chips;
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(STRAW), (pose, buffer) -> {
            for (Reaction.Piece piece : chips) chip(pose, buffer, piece, light);
        });
    }

    /** Everything hanging turns about the point the rope is tied to. */
    private static void swing(DummyRenderState state, PoseStack pose) {
        float angle = (float) Math.hypot(state.swingX, state.swingZ);
        if (state.drop <= 0 || angle < 1.0E-4F) return;
        pose.translate(0, state.drop, 0);
        pose.rotate(new Quaternionf().rotationAxis(angle, -state.swingZ / angle, 0, state.swingX / angle));
        pose.translate(0, -state.drop, 0);
    }

    @Override
    protected void setupRotations(DummyRenderState state, PoseStack pose, float bodyRot, float scale) {
        super.setupRotations(state, pose, bodyRot, scale);
        swing(state, pose);
    }

    /** A little box of straw, textured at the model's 16 pixels a block. */
    /** A flat pixel blade, one of three on the chip texture, seen from both sides. */
    private static void chip(PoseStack.Pose pose, VertexConsumer buffer, Reaction.Piece piece, int light) {
        Chip chip = piece.chip();
        Chip.At at = piece.at();
        Quaternionf turn = new Quaternionf().rotationY(at.yaw()).rotateX(at.pitch()).rotateZ(at.roll());
        blade(pose, buffer, new Vector3f((float) at.x(), (float) at.y(), (float) at.z()), turn, at.scale(), chip.u % 3, light);
    }

    private static void blade(PoseStack.Pose pose, VertexConsumer buffer, Vector3f centre, Quaternionf turn, float scale,
        int variant, int light) {
        float hx = 2.5F / 16.0F * scale, hy = 3.0F / 16.0F * scale;
        float u0 = variant * 5 / 16.0F, u1 = u0 + 5 / 16.0F, v1 = 6 / 16.0F;
        // one face only: this render type shows both sides, and a second face in the same plane flickers
        Vector3f normal = turn.transform(new Vector3f(0, 0, 1));
        for (int i = 0; i < 4; i++) {
            float s = i == 0 || i == 3 ? -1 : 1, t = i < 2 ? -1 : 1;
            Vector3f p = turn.transform(new Vector3f(s * hx, t * hy, 0)).add(centre);
            buffer.addVertex(pose, p.x, p.y, p.z).setColor(-1).setUv(s < 0 ? u0 : u1, t < 0 ? v1 : 0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, normal.x, normal.y, normal.z);
        }
    }

    /** The straw it has lost, lying around it; each blade always lands in the same place. */
    private static void pile(DummyRenderState state, PoseStack pose, SubmitNodeCollector collector) {
        float wear = state.wear;
        DoubleBinaryOperator ground = state.ground;
        int seed = state.seed, light = state.lightCoords;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(STRAW), (last, buffer) -> {
            Random random = new Random(seed * 31L);
            float count = wear * PILE;
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * Math.PI * 2, far = 0.2 + 0.65 * Math.sqrt(random.nextDouble());
                double x = Math.cos(angle) * far, z = Math.sin(angle) * far;
                Vector3f centre = new Vector3f((float) x, (float) ground.applyAsDouble(x, z) + 0.006F + 0.0005F * i, (float) z);
                Quaternionf flat = new Quaternionf().rotationY(random.nextFloat() * 6.28F).rotateX((float) Math.PI / 2);
                blade(last, buffer, centre, flat, Math.min(1, count - i) * (0.55F + 0.35F * random.nextFloat()), i % 3, light);
            }
        });
    }

    private static final int PILE = 48;
    private static final Identifier FRAY1 = WhimsyDummy.id("textures/entity/fray1.png");
    private static final Identifier FRAY2 = WhimsyDummy.id("textures/entity/fray2.png");

    /** The seams opening: torn cloth over the sack, and straw pushing out of it. */
    private static final class Fray extends RenderLayer<DummyRenderState, DummyModel> {
        /** Where straw bursts out, in the sack's pixels, and the way it points. Opens in this order. */
        private static final float[][] LEAKS = {{7.5F, -4, 3, 1, 0, 0}, {-7.5F, -6, -2, -1, 0, 0}, {2, -5, 8, 0, 0, 1},
            {-5, -3, -8, -1, 1, -1}, {6, -9, -7, 1, -1, -1}, {-3, -9, 8, 0, 0, 1}, {9, -6, -2, 1, 0, 0},
            {-9, -7, 3, -1, 0, 0}, {5, -1, 6, 1, 1, 1}, {-6, -12, 0, -1, -1, 0}, {5, -12, 3, 1, -1, 0},
            {4, -2, -8, 1, 1, -1}};

        Fray(DummyRenderer parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DummyRenderState state, float yRot,
            float xRot) {
            float wear = state.wear;
            if (wear < 0.15F) return;
            collector.submitModel(getParentModel(), state, poseStack, wear < 0.55F ? FRAY1 : FRAY2, light,
                OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.pushPose();
            DummyModel model = getParentModel();
            for (ModelPart part : new ModelPart[] {model.rootBone, model.body}) part.translateAndRotate(poseStack);
            int seed = state.seed;
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(STRAW), (pose, buffer) -> {
                Random random = new Random(seed);
                float open = (wear - 0.15F) / 0.85F * LEAKS.length;
                for (int i = 0; i < LEAKS.length && i < open; i++) {
                    float[] leak = LEAKS[i];
                    Vector3f out = new Vector3f(leak[3], leak[4], leak[5]).normalize();
                    float grown = Math.min(1, open - i);
                    for (int b = 0; b < 3; b++) {
                        Vector3f way = new Vector3f(out).add(random.nextFloat() - 0.5F, random.nextFloat() - 0.5F,
                            random.nextFloat() - 0.5F).normalize();
                        Vector3f centre = new Vector3f(leak[0], leak[1], leak[2]).div(16).add(new Vector3f(way).mul(grown * 0.1F));
                        Quaternionf turn = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), way);
                        blade(pose, buffer, centre, turn, grown * 0.75F, b, light);
                    }
                }
            });
            poseStack.popPose();
        }
    }

    /**
     * From the tie point down into the head. Drawn as a layer so that its lower end is read off the head's own pose:
     * whatever a reaction does to the sack, the rope goes with it.
     */
    private static final class Rope extends RenderLayer<DummyRenderState, DummyModel> {
        Rope(DummyRenderer parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DummyRenderState state, float yRot,
            float xRot) {
            if (state.drop <= 0) return;
            PoseStack head = new PoseStack();
            ModelPart part = getParentModel().root();
            part.translateAndRotate(head);
            for (String name : new String[] {"root", "body", "head"}) {
                part = part.getChild(name);
                part.translateAndRotate(head);
            }
            // just inside the top of the head, so no angle shows a gap
            Vector3f low = head.last().pose().transformPosition(new Vector3f(0, -(DummyModel.CROWN - 1) / 16, 0));
            Vector3f high = new Vector3f(0, 1.501F - state.drop, 0);
            Vector3f along = new Vector3f(high).sub(low);
            float length = along.length();
            if (length < 1.0E-4F) return;
            along.div(length);
            Vector3f side = new Vector3f(along).cross(0, 0, 1).normalize(1 / 16.0F);
            Vector3f front = new Vector3f(along).cross(side).normalize(1 / 16.0F);
            Vector3f[] ring = {new Vector3f(side).add(front), new Vector3f(side).sub(front),
                new Vector3f(side).negate().sub(front), new Vector3f(front).sub(side)};
            float v = Math.min(1, length);
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(ROPE), (pose, buffer) -> {
                for (int i = 0; i < 4; i++) {
                    Vector3f a = ring[i], b = ring[(i + 1) % 4];
                    Vector3f normal = new Vector3f(a).add(b).normalize();
                    Vector3f[] corners = {new Vector3f(low).add(a), new Vector3f(low).add(b), new Vector3f(high).add(b),
                        new Vector3f(high).add(a)};
                    for (int c = 0; c < 4; c++) {
                        Vector3f at = corners[c];
                        buffer.addVertex(pose, at.x, at.y, at.z).setColor(-1)
                            .setUv(c == 1 || c == 2 ? 2 / 16.0F : 0, c < 2 ? v : 0).setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(light).setNormal(pose, normal.x, normal.y, normal.z);
                    }
                }
            });
        }
    }

    /** The arrows, each hanging on the part it hit so that it moves with it. */
    private final class Arrows extends RenderLayer<DummyRenderState, DummyModel> {
        private final ArrowModel model;
        private final ArrowRenderState arrow = new ArrowRenderState();

        Arrows(DummyRenderer parent, ArrowModel model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, DummyRenderState state, float yRot,
            float xRot) {
            for (StuckArrow stuck : state.arrows) {
                ArrowPlacer.Placement placement = placement(stuck);
                poseStack.pushPose();
                ModelPart part = getParentModel().root();
                Vector3f scale = new Vector3f(1);
                for (String name : placement.path()) {
                    part = part.getChild(name);
                    part.translateAndRotate(poseStack);
                    scale.mul(part.xScale, part.yScale, part.zScale);
                }
                Vector3f at = placement.at(), d = placement.dir();
                poseStack.translate(at.x, at.y, at.z);
                // the arrow itself never stretches with the sack
                poseStack.scale(1 / scale.x, 1 / scale.y, 1 / scale.z);
                poseStack.rotateDegrees(Axis.YP, (float) Math.toDegrees(Math.atan2(d.x, d.z)) - 90);
                poseStack.rotateDegrees(Axis.ZP, (float) Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
                Identifier texture = switch (stuck.kind()) {
                    case TIPPED -> TippableArrowRenderer.TIPPED_ARROW_LOCATION;
                    case SPECTRAL -> SpectralArrowRenderer.SPECTRAL_ARROW_LOCATION;
                    case PLAIN -> TippableArrowRenderer.NORMAL_ARROW_LOCATION;
                };
                collector.submitModel(this.model, this.arrow, poseStack, texture, light, OverlayTexture.NO_OVERLAY,
                    state.outlineColor);
                poseStack.popPose();
            }
        }
    }

    @Override
    protected boolean shouldShowName(Dummy entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }
}
