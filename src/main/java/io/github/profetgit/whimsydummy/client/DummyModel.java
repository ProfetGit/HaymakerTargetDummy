package io.github.profetgit.whimsydummy.client;

import static io.github.profetgit.whimsydummy.client.react.DummyPose.*;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import io.github.profetgit.whimsydummy.client.react.DummyPose;
//? if >=26.1 {
import net.minecraft.client.model.EntityModel;
//?} else {
/*import io.github.profetgit.whimsydummy.entity.Dummy;
import net.minecraft.client.model.HierarchicalModel;
*///?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The mesh in its rest pose ({@link DummyMesh}), and how a {@link DummyPose} moves it. */
//? if >=26.1 {
public final class DummyModel extends EntityModel<DummyRenderState> {
//?} else {
/*public final class DummyModel extends HierarchicalModel<Dummy> {
*///?}
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(WhimsyDummy.id("dummy"), "main");

    /** Pixels from the post's pivot (the plinth's top) to the sack's. */
    private static final float POST = 6;
    /** Share of a lean the post takes; the sack on it takes all of it. */
    private static final float POST_LEAN = 0.45F;
    /** Pixels from the head's pivot to its top, where a rope is tied. */
    static final float CROWN = 10;
    /** The knot's height at rest, from the plinth's pivot: post, neck and head. */
    private static final float REST_KNOT = -POST - 14 - CROWN;
    private static final float HANG_TILT = 0.5F;
    /** The sack's lowest corners, from its pivot. */
    private static final float[][] FOOT = {{7, 0, 8}, {5, 1, 5}, {8, -1, 7}};

    /** Pivot on the plinth: carries the post and the sack. */
    final ModelPart rootBone;
    final ModelPart stub;
    private final ModelPart post;
    final ModelPart body;
    final ModelPart head;
    final ModelPart leftArm;
    final ModelPart rightArm;
    final ModelPart tuft;

    public DummyModel(ModelPart root) {
//? if >=26.1 {
        super(root);
//?} else
        /*this.whole = root;*/
        this.rootBone = root.getChild("root");
        this.post = root.getChild("post");
        this.stub = this.rootBone.getChild("stub");
        this.body = this.rootBone.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.tuft = this.head.getChild("tuft");
    }

//? if >=26.1 {
    @Override
    public void setupAnim(DummyRenderState state) {
        super.setupAnim(state);
        pose(state);
    }
//?} else {
/*    private final ModelPart whole;
    DummyRenderState state = new DummyRenderState();

    @Override
    public ModelPart root() {
        return this.whole;
    }

    @Override
    public void setupAnim(Dummy dummy, float limbSwing, float limbSwingAmount, float age, float yRot, float xRot) {
        this.whole.getAllParts().forEach(ModelPart::resetPose);
        pose(this.state);
    }
*///?}

    private void pose(DummyRenderState state) {
        boolean hanging = state.drop > 0;
        this.post.visible = !hanging;
        this.stub.visible = !hanging;
        if (!state.moving) return;
        apply(state.react, hanging ? HANG_TILT : 1);
        if (hanging) tie();
    }

    private void apply(DummyPose p, float share) {
        float leanX = (p.get(LEAN_X) + p.get(BODY_X)) * share, leanZ = (p.get(LEAN_Z) + p.get(BODY_Z)) * share;
        Quaternionf post = tilt(p.get(LEAN_X) * POST_LEAN, p.get(LEAN_Z) * POST_LEAN);
        Quaternionf sack = tilt(leanX, leanZ).rotateY(p.get(SPIN) * Mth.DEG_TO_RAD);
        this.body.xScale = 1 + p.get(SCALE_X);
        this.body.yScale = 1 + p.get(SCALE_Y);
        this.body.zScale = 1 + p.get(SCALE_Z);

        float length = POST + p.get(HOP);
        length += lift(post, sack, length);
        rotate(this.stub, post);
        this.stub.yScale = length / POST;
        Vector3f top = post.transform(new Vector3f(0, -length, 0));
        this.body.setPos(top.x, top.y, top.z);
        rotate(this.body, sack);

        this.head.zRot += p.get(HEAD_X) * Mth.DEG_TO_RAD;
        this.head.xRot -= p.get(HEAD_Z) * Mth.DEG_TO_RAD;
        this.head.yRot += p.get(HEAD_TURN) * Mth.DEG_TO_RAD;
        this.head.y -= p.get(HEAD_UP);

        this.leftArm.zRot -= p.get(LEFT_LIFT) * Mth.DEG_TO_RAD;
        this.leftArm.yRot -= p.get(LEFT_BACK) * Mth.DEG_TO_RAD;
        this.leftArm.xRot += p.get(LEFT_ROLL) * Mth.DEG_TO_RAD;
        this.rightArm.zRot += p.get(RIGHT_LIFT) * Mth.DEG_TO_RAD;
        this.rightArm.yRot += p.get(RIGHT_BACK) * Mth.DEG_TO_RAD;
        this.rightArm.xRot += p.get(RIGHT_ROLL) * Mth.DEG_TO_RAD;

        this.tuft.zRot += p.get(TUFT_X) * Mth.DEG_TO_RAD;
        this.tuft.xRot -= p.get(TUFT_Z) * Mth.DEG_TO_RAD;
        this.tuft.yRot += p.get(TUFT_TURN) * Mth.DEG_TO_RAD;
    }

    /**
     * On a rope there is no post to bend or hop on, and the swing is the renderer's. Whatever else the reaction does,
     * the sack turns about the top of its head, which stays where the rope holds it.
     */
    private void tie() {
        this.body.setPos(0, -POST, 0);
        this.head.xRot *= HANG_TILT;
        this.head.zRot *= HANG_TILT;
        PoseStack pose = new PoseStack();
        this.body.translateAndRotate(pose);
        this.head.translateAndRotate(pose);
        Vector3f knot = pose.last().pose().transformPosition(new Vector3f(0, -CROWN / 16, 0)).mul(16);
        this.body.x -= knot.x;
        this.body.y += REST_KNOT - knot.y;
        this.body.z -= knot.z;
    }

    /** Tips the top toward +x by {@code x} and toward +z by {@code z} degrees (the model's y points down). */
    private static Quaternionf tilt(float x, float z) {
        float angle = (float) Math.hypot(x, z) * Mth.DEG_TO_RAD;
        if (angle < 1.0E-5F) return new Quaternionf();
        return new Quaternionf().rotationAxis(angle, new Vector3f(-z, 0, x).normalize());
    }

    private static void rotate(ModelPart part, Quaternionf q) {
        Vector3f angles = q.getEulerAnglesZYX(new Vector3f());
        part.setRotation(angles.x, angles.y, angles.z);
    }

    /** Pixels the post must slide out so no corner of the sack goes into the plinth or the ground. */
    private float lift(Quaternionf post, Quaternionf sack, float length) {
        Vector3f top = post.transform(new Vector3f(0, -length, 0));
        float lift = 0;
        Vector3f p = new Vector3f();
        for (float[] corner : FOOT) {
            for (int signs = 0; signs < 4; signs++) {
                p.set(corner[0] * ((signs & 1) == 0 ? 1 : -1) * this.body.xScale, corner[1] * this.body.yScale,
                    corner[2] * ((signs & 2) == 0 ? 1 : -1) * this.body.zScale);
                sack.transform(p).add(top);
                // the plinth is two pixels high under the post; past its edge only the ground is left
                float out = Math.clamp((Math.max(Math.abs(p.x), Math.abs(p.z)) - 5) / 2, 0, 1);
                float needed = 2 - 1.5F * out * out * (3 - 2 * out);
                lift = Math.max(lift, needed - (2 - p.y));
            }
        }
        return lift;
    }
}
