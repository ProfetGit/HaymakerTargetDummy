package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The mesh in its rest pose ({@link DummyMesh}). */
public final class DummyModel extends EntityModel<DummyRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(WhimsyDummy.id("dummy"), "main");

    /** The static plinth. */
    final ModelPart post;
    /** Pivot on the ground: sway and spin turn this; everything above the plinth hangs on it. */
    final ModelPart sway;
    final ModelPart body;
    final ModelPart head;
    final ModelPart leftArm;
    final ModelPart rightArm;
    final ModelPart tuft;

    public DummyModel(ModelPart root) {
        super(root);
        this.post = root.getChild("post");
        this.sway = root.getChild("root");
        this.body = this.sway.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.tuft = this.head.getChild("tuft");
    }

    /** Turns the world-space lean into the model's own axes (it faces -z, its y points down). */
    @Override
    public void setupAnim(DummyRenderState state) {
        super.setupAnim(state);
        float yaw = state.bodyRot * Mth.DEG_TO_RAD;
        float sideways = state.swayX * Mth.cos(yaw) + state.swayZ * Mth.sin(yaw);
        float depth = state.swayX * Mth.sin(yaw) - state.swayZ * Mth.cos(yaw);
        this.sway.xRot = -depth * Mth.DEG_TO_RAD;
        this.sway.zRot = sideways * Mth.DEG_TO_RAD;
    }
}
