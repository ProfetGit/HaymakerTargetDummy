package io.github.profetgit.whimsydummy.client;

//? if <26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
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
import java.util.Map;
import java.util.Random;
import java.util.function.DoubleBinaryOperator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.SpectralArrowRenderer;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// 1.x draws at once instead of collecting; the geometry is the same as in DummyRenderer
public final class OldDummyRenderer extends LivingEntityRenderer<Dummy, DummyModel> {
    private static final ResourceLocation STITCHES = WhimsyDummy.id("textures/entity/dummy.png");
    private static final ResourceLocation X_EYES = WhimsyDummy.id("textures/entity/dummy_x.png");
    private static final ResourceLocation LIDS = WhimsyDummy.id("textures/entity/dummy_lids.png");
    private static final ResourceLocation STRAW = WhimsyDummy.id("textures/entity/straw_chip.png");
    private static final ResourceLocation ROPE = ResourceLocation.withDefaultNamespace("textures/block/brown_wool.png");
    private static final ResourceLocation FRAY1 = WhimsyDummy.id("textures/entity/fray1.png");
    private static final ResourceLocation FRAY2 = WhimsyDummy.id("textures/entity/fray2.png");
    private static final int PILE = 48;

    // set while the editor draws its own preview
    static boolean preview;

    private final DummyModel rest;
    private final Map<StuckArrow, ArrowPlacer.Placement> placements = new HashMap<>();

    public OldDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new DummyModel(context.bakeLayer(DummyModel.LAYER)), 0.5F);
        this.rest = new DummyModel(context.bakeLayer(DummyModel.LAYER));
        this.addLayer(new OldHeldItemLayer(this));
        this.addLayer(new Fray(this));
        this.addLayer(new Rope(this));
        this.addLayer(new Arrows(this));
    }

    public ArrowPlacer.Placement placement(StuckArrow arrow) {
        if (this.placements.size() > 256) this.placements.clear();
        return this.placements.computeIfAbsent(arrow, a -> ArrowPlacer.place(this.rest.root(), a));
    }

    @Override
    public ResourceLocation getTextureLocation(Dummy dummy) {
        DummyRenderState state = this.model.state;
        if (state.moving && state.react.get(DummyPose.DIZZY) > 0.5F) {
            return state.eyes.equals("x") ? STITCHES : X_EYES;
        }
        return texture(state.eyes);
    }

    static ResourceLocation texture() {
        return texture(Config.get().eyes);
    }

    static ResourceLocation texture(String eyes) {
        return switch (eyes) {
            case "x" -> X_EYES;
            case "lids" -> LIDS;
            default -> STITCHES;
        };
    }

    private void extract(Dummy entity, DummyRenderState state, float partialTicks) {
        Reaction reaction = Reaction.of(entity);
        double now = Reaction.time(entity.tickCount + partialTicks);
        state.react.clear();
        state.moving = reaction.pose(now, state.react);
        state.chips = reaction.pieces(now);
        state.arrows = entity.arrows();
        state.wear = preview ? 0 : reaction.wear(now);
        state.seed = entity.getId();
        state.ground = state.wear > 0 ? Reaction.ground(entity) : null;
        state.drop = preview ? 0 : entity.drop();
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
        state.hand = held;
    }

    @Override
    public void render(Dummy dummy, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        DummyRenderState state = this.model.state;
        extract(dummy, state, partialTicks);
        super.render(dummy, yaw, partialTicks, pose, buffers, light);
        if (state.wear > 0) pile(state, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(STRAW)), light);
        if (!state.chips.isEmpty()) {
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(STRAW));
            for (Reaction.Piece piece : state.chips) chip(pose.last(), buffer, piece, light);
        }
    }

    private static void swing(DummyRenderState state, PoseStack pose) {
        float angle = (float) Math.hypot(state.swingX, state.swingZ);
        if (state.drop <= 0 || angle < 1.0E-4F) return;
        pose.translate(0, state.drop, 0);
        pose.mulPose(new Quaternionf().rotationAxis(angle, -state.swingZ / angle, 0, state.swingX / angle));
        pose.translate(0, -state.drop, 0);
    }

*///?}
//? if >=1.21 && <26.1 {
/*    @Override
    protected void setupRotations(Dummy dummy, PoseStack pose, float bob, float bodyRot, float partialTicks, float scale) {
        super.setupRotations(dummy, pose, bob, bodyRot, partialTicks, scale);
        swing(this.model.state, pose);
    }
*///?} else if <1.21 {
/*    @Override
    protected void setupRotations(Dummy dummy, PoseStack pose, float bob, float bodyRot, float partialTicks) {
        super.setupRotations(dummy, pose, bob, bodyRot, partialTicks);
        swing(this.model.state, pose);
    }
*///?}
//? if <26.1 {
/*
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
        Vector3f normal = turn.transform(new Vector3f(0, 0, 1));
        for (int i = 0; i < 4; i++) {
            float s = i == 0 || i == 3 ? -1 : 1, t = i < 2 ? -1 : 1;
            Vector3f p = turn.transform(new Vector3f(s * hx, t * hy, 0)).add(centre);
            OldDraw.vertex(buffer, pose, p.x, p.y, p.z, s < 0 ? u0 : u1, t < 0 ? v1 : 0, light, normal.x, normal.y, normal.z);
        }
    }

    private static void pile(DummyRenderState state, PoseStack.Pose last, VertexConsumer buffer, int light) {
        float wear = state.wear;
        DoubleBinaryOperator ground = state.ground;
        int seed = state.seed;
            Random random = new Random(seed * 31L);
            float count = wear * PILE;
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * Math.PI * 2, far = 0.2 + 0.65 * Math.sqrt(random.nextDouble());
                double x = Math.cos(angle) * far, z = Math.sin(angle) * far;
                Vector3f centre = new Vector3f((float) x, (float) ground.applyAsDouble(x, z) + 0.006F + 0.0005F * i, (float) z);
                Quaternionf flat = new Quaternionf().rotationY(random.nextFloat() * 6.28F).rotateX((float) Math.PI / 2);
                blade(last, buffer, centre, flat, Math.min(1, count - i) * (0.55F + 0.35F * random.nextFloat()), i % 3, light);
            }
    }

    private static final class Fray extends RenderLayer<Dummy, DummyModel> {
        private static final float[][] LEAKS = {{7.5F, -4, 3, 1, 0, 0}, {-7.5F, -6, -2, -1, 0, 0}, {2, -5, 8, 0, 0, 1},
            {-5, -3, -8, -1, 1, -1}, {6, -9, -7, 1, -1, -1}, {-3, -9, 8, 0, 0, 1}, {9, -6, -2, 1, 0, 0},
            {-9, -7, 3, -1, 0, 0}, {5, -1, 6, 1, 1, 1}, {-6, -12, 0, -1, -1, 0}, {5, -12, 3, 1, -1, 0},
            {4, -2, -8, 1, 1, -1}};

        Fray(OldDummyRenderer parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, Dummy dummy, float limbSwing,
            float limbSwingAmount, float partial, float age, float yRot, float xRot) {
            DummyModel model = getParentModel();
            DummyRenderState state = model.state;
            float wear = state.wear;
            if (wear < 0.15F) return;
            OldDraw.model(model, poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(wear < 0.55F ? FRAY1 : FRAY2)), light);
            poseStack.pushPose();
            for (ModelPart part : new ModelPart[] {model.rootBone, model.body}) part.translateAndRotate(poseStack);
            int seed = state.seed;
            PoseStack.Pose pose = poseStack.last();
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(STRAW));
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
            poseStack.popPose();
        }
    }

    private static final class Rope extends RenderLayer<Dummy, DummyModel> {
        Rope(OldDummyRenderer parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, Dummy dummy, float limbSwing,
            float limbSwingAmount, float partial, float age, float yRot, float xRot) {
            DummyRenderState state = getParentModel().state;
            if (state.drop <= 0) return;
            PoseStack head = new PoseStack();
            ModelPart part = getParentModel().root();
            part.translateAndRotate(head);
            for (String name : new String[] {"root", "body", "head"}) {
                part = part.getChild(name);
                part.translateAndRotate(head);
            }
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
            PoseStack.Pose pose = poseStack.last();
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(ROPE));
                for (int i = 0; i < 4; i++) {
                    Vector3f a = ring[i], b = ring[(i + 1) % 4];
                    Vector3f normal = new Vector3f(a).add(b).normalize();
                    Vector3f[] corners = {new Vector3f(low).add(a), new Vector3f(low).add(b), new Vector3f(high).add(b),
                        new Vector3f(high).add(a)};
                    for (int c = 0; c < 4; c++) {
                        Vector3f at = corners[c];
                        OldDraw.vertex(buffer, pose, at.x, at.y, at.z, c == 1 || c == 2 ? 2 / 16.0F : 0, c < 2 ? v : 0, light,
                            normal.x, normal.y, normal.z);
                    }
                }
        }
    }

    private final class Arrows extends RenderLayer<Dummy, DummyModel> {
        Arrows(OldDummyRenderer parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, Dummy dummy, float limbSwing,
            float limbSwingAmount, float partial, float age, float yRot, float xRot) {
            for (StuckArrow stuck : getParentModel().state.arrows) {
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
                poseStack.scale(1 / scale.x, 1 / scale.y, 1 / scale.z);
                poseStack.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(d.x, d.z)) - 90));
                poseStack.mulPose(Axis.ZP.rotationDegrees((float) Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))));
                ResourceLocation texture = switch (stuck.kind()) {
                    case TIPPED -> TippableArrowRenderer.TIPPED_ARROW_LOCATION;
                    case SPECTRAL -> SpectralArrowRenderer.SPECTRAL_ARROW_LOCATION;
                    case PLAIN -> TippableArrowRenderer.NORMAL_ARROW_LOCATION;
                };
                arrow(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light);
                poseStack.popPose();
            }
        }
    }

    // vanilla's arrow of this era, which has no model to hand over
    private static void arrow(PoseStack pose, VertexConsumer buffer, int light) {
        pose.mulPose(Axis.XP.rotationDegrees(45));
        pose.scale(0.05625F, 0.05625F, 0.05625F);
        pose.translate(-4, 0, 0);
        PoseStack.Pose end = pose.last();
        float[][] tail = {{-2, -2, 0, 5}, {-2, 2, 5, 5}, {2, 2, 5, 10}, {2, -2, 0, 10}};
        for (float[] c : tail) corner(end, buffer, -7, c[0], c[1], c[2] / 32.0F, c[3] / 32.0F, 1, 0, light);
        for (int side = 0; side < 4; side++) {
            pose.mulPose(Axis.XP.rotationDegrees(90));
            PoseStack.Pose face = pose.last();
            corner(face, buffer, -8, -2, 0, 0, 0, 0, 1, light);
            corner(face, buffer, 8, -2, 0, 0.5F, 0, 0, 1, light);
            corner(face, buffer, 8, 2, 0, 0.5F, 5 / 32.0F, 0, 1, light);
            corner(face, buffer, -8, 2, 0, 0, 5 / 32.0F, 0, 1, light);
        }
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
        int nx, int nz, int light) {
        OldDraw.vertex(buffer, pose, x, y, z, u, v, light, nx, nz, 0);
    }

    @Override
    protected boolean shouldShowName(Dummy entity) {
        return !preview && super.shouldShowName(entity)
            && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }
}
*///?}
