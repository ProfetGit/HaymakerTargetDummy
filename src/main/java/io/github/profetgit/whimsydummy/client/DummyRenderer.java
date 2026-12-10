package io.github.profetgit.whimsydummy.client;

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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The one place that names vanilla's entity render classes, so a port's changes land here. */
public final class DummyRenderer extends LivingEntityRenderer<Dummy, DummyRenderState, DummyModel> {
    private static final Identifier STITCHES = WhimsyDummy.id("textures/entity/dummy.png");
    private static final Identifier X_EYES = WhimsyDummy.id("textures/entity/dummy_x.png");
    private static final Identifier LIDS = WhimsyDummy.id("textures/entity/dummy_lids.png");
    private static final Identifier STRAW = WhimsyDummy.id("textures/entity/straw_chip.png");

    private final DummyModel rest;
    private final Map<StuckArrow, ArrowPlacer.Placement> placements = new HashMap<>();

    public DummyRenderer(EntityRendererProvider.Context context) {
        super(context, new DummyModel(context.bakeLayer(DummyModel.LAYER)), 0.5F);
        this.rest = new DummyModel(context.bakeLayer(DummyModel.LAYER));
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
            return Config.get().eyes.equals("x") ? STITCHES : X_EYES;
        }
        return texture();
    }

    /** The chosen face, read every frame so the setting applies at once. */
    static Identifier texture() {
        return switch (Config.get().eyes) {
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
    }

    @Override
    public void submit(DummyRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        if (state.chips.isEmpty()) return;
        List<Reaction.Piece> chips = state.chips;
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(STRAW), (pose, buffer) -> {
            for (Reaction.Piece piece : chips) chip(pose, buffer, piece, light);
        });
    }

    /** A little box of straw, textured at the model's 16 pixels a block. */
    private static void chip(PoseStack.Pose pose, VertexConsumer buffer, Reaction.Piece piece, int light) {
        Chip chip = piece.chip();
        Chip.At at = piece.at();
        Quaternionf turn = new Quaternionf().rotationY(at.yaw()).rotateX(at.pitch()).rotateZ(at.roll());
        float hx = chip.width / 32.0F * at.scale(), hy = chip.length / 32.0F * at.scale(), hz = chip.depth / 32.0F * at.scale();
        for (Direction face : Direction.values()) {
            Vector3f n = new Vector3f(face.getStepX(), face.getStepY(), face.getStepZ());
            Vector3f a = switch (face.getAxis()) {
                case X -> new Vector3f(0, 0, 1);
                case Y, Z -> new Vector3f(1, 0, 0);
            };
            Vector3f b = face.getAxis() == Direction.Axis.Y ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
            int w = face.getAxis() == Direction.Axis.X ? chip.depth : chip.width;
            int h = face.getAxis() == Direction.Axis.Y ? chip.depth : chip.length;
            float u0 = chip.u / 16.0F, v0 = chip.v / 16.0F, u1 = u0 + w / 16.0F, v1 = v0 + h / 16.0F;
            Vector3f normal = turn.transform(new Vector3f(n));
            for (int i = 0; i < 4; i++) {
                float s = i == 0 || i == 3 ? -1 : 1, t = i < 2 ? -1 : 1;
                Vector3f p = new Vector3f(a).mul(s).add(new Vector3f(b).mul(t)).add(n).mul(hx, hy, hz);
                turn.transform(p).add((float) at.x(), (float) at.y(), (float) at.z());
                buffer.addVertex(pose, p.x, p.y, p.z).setColor(-1).setUv(s < 0 ? u0 : u1, t < 0 ? v0 : v1)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, normal.x, normal.y, normal.z);
            }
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
