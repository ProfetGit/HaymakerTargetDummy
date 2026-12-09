package io.github.profetgit.whimsydummy.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Copied from dev/art/out/ScarecrowMesh.java.txt (dev/art/export.py); change the model there, not here. */
final class ScarecrowMesh {
    private ScarecrowMesh() {}

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rootBone = root.addOrReplaceChild("root", CubeListBuilder.create(),
            PartPose.offset(0, 24, 0));
        PartDefinition post = rootBone.addOrReplaceChild("post", CubeListBuilder.create()
            .texOffs(76, 48).addBox(-6, -2, -2, 12, 2, 4)
            .texOffs(108, 48).addBox(-2, -2, -6, 4, 2, 4)
            .texOffs(0, 56).addBox(-2, -2, 2, 4, 2, 4)
            .texOffs(0, 0).addBox(-2, -24, -2, 4, 22, 4)
            .texOffs(20, 48).addBox(-2.5F, -13, -2.5F, 5, 2, 5),
            PartPose.offset(0, 0, 0));
        PartDefinition body = rootBone.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(40, 48).addBox(-6, -1, -3, 12, 1, 6)
            .texOffs(40, 39).addBox(-5.5F, -2, -3.5F, 11, 1, 7)
            .texOffs(0, 26).addBox(-6, -7, -4, 12, 5, 8)
            .texOffs(76, 39).addBox(-3.5F, -8, -3.5F, 7, 1, 7)
            .texOffs(0, 62).addBox(-20, -4.5F, -1, 40, 2, 2)
            .texOffs(16, 56).addBox(17, -5, -1.5F, 1, 3, 3)
            .texOffs(24, 56).addBox(-18, -5, -1.5F, 1, 3, 3),
            PartPose.offset(0, -13, 0));
        body.addOrReplaceChild("rope_x_a", CubeListBuilder.create().texOffs(8, 66).addBox(-4, -0.5F, -0.5F, 8, 1, 1),
            PartPose.offsetAndRotation(0, -4, 4, 0, 0, 0.6109F));
        body.addOrReplaceChild("rope_x_b", CubeListBuilder.create().texOffs(26, 66).addBox(-4, -0.5F, -0.5F, 8, 1, 1),
            PartPose.offsetAndRotation(0, -4, 3.75F, 0, 0, -0.6109F));
        body.addOrReplaceChild("straw_neck_l", CubeListBuilder.create().texOffs(44, 66).addBox(0, -0.5F, -0.5F, 4, 1, 1),
            PartPose.offsetAndRotation(3.5F, -7.5F, -1, 0, 0, 0.3927F));
        body.addOrReplaceChild("straw_neck_r", CubeListBuilder.create().texOffs(54, 66).addBox(-4, -0.5F, -0.5F, 4, 1, 1),
            PartPose.offsetAndRotation(-3.5F, -7.5F, -1, 0, 0, -0.3927F));
        body.addOrReplaceChild("straw_bib_l", CubeListBuilder.create().texOffs(84, 62).addBox(-0.5F, 0, -0.5F, 1, 3, 1),
            PartPose.offsetAndRotation(2, -7, -4.5F, 0, 0, -0.3927F));
        body.addOrReplaceChild("straw_bib_r", CubeListBuilder.create().texOffs(88, 62).addBox(-0.5F, 0, -0.5F, 1, 3, 1),
            PartPose.offsetAndRotation(-2.5F, -7, -4.5F, 0, 0, 0.3927F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(80, 0).addBox(-4.5F, -8, -4.5F, 9, 8, 9)
            .texOffs(92, 62).addBox(-0.5F, -4, -5.5F, 1, 2, 1),
            PartPose.offsetAndRotation(0, -8, 0, 0, 0, 0.0873F));
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create()
            .texOffs(16, 0).addBox(-8, -1.5F, -8, 16, 2, 16)
            .texOffs(40, 26).addBox(-4, -5.5F, -4, 8, 4, 8)
            .texOffs(96, 62).addBox(8, -0.5F, -6, 1, 1, 2)
            .texOffs(70, 66).addBox(8, -1.5F, 2, 1, 1, 1)
            .texOffs(74, 66).addBox(-9, -0.5F, -3, 1, 1, 1)
            .texOffs(102, 62).addBox(-10, -0.5F, 3, 2, 1, 2)
            .texOffs(78, 66).addBox(3, -0.5F, -9, 2, 1, 1)
            .texOffs(84, 66).addBox(-4, -1.5F, -9, 1, 1, 1)
            .texOffs(110, 62).addBox(0, -0.5F, 8, 2, 1, 2)
            .texOffs(88, 66).addBox(-6, -1.5F, 8, 1, 1, 1),
            PartPose.offsetAndRotation(0, -7.5F, 0, 0, 0, -0.1745F));
        hat.addOrReplaceChild("straw_sprig", CubeListBuilder.create().texOffs(64, 66).addBox(-2, -0.5F, -0.5F, 2, 1, 1),
            PartPose.offsetAndRotation(-4, -2.5F, -0.5F, 0, 0, 0.3927F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(104, 39).addBox(0, -2, -2, 6, 4, 4)
            .texOffs(32, 56).addBox(6, -1.5F, -1.5F, 1, 3, 3)
            .texOffs(100, 26).addBox(7, -2.5F, -2, 3, 5, 4),
            PartPose.offsetAndRotation(6, -4, 0, 0, 0, 0.1396F));
        left_arm.addOrReplaceChild("straw_left_up", CubeListBuilder.create().texOffs(92, 66).addBox(-0.5F, -0.5F, -0.5F, 3, 1, 1),
            PartPose.offsetAndRotation(9, -2, -0.5F, 0, 0, -0.3927F));
        left_arm.addOrReplaceChild("straw_left_down", CubeListBuilder.create().texOffs(100, 66).addBox(-0.5F, -0.5F, -0.5F, 3, 1, 1),
            PartPose.offsetAndRotation(9, 2, 0.5F, 0, 0, 0.3927F));
        left_arm.addOrReplaceChild("straw_left_front", CubeListBuilder.create().texOffs(108, 66).addBox(-0.5F, -0.5F, -0.5F, 2, 1, 1),
            PartPose.offsetAndRotation(9, 0.5F, -2, 0, 0, 0.3927F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 48).addBox(-6, -2, -2, 6, 4, 4)
            .texOffs(40, 56).addBox(-7, -1.5F, -1.5F, 1, 3, 3)
            .texOffs(114, 26).addBox(-10, -2.5F, -2, 3, 5, 4),
            PartPose.offsetAndRotation(-6, -4, 0, 0, 0, -0.0873F));
        right_arm.addOrReplaceChild("straw_right_up", CubeListBuilder.create().texOffs(114, 66).addBox(-1.5F, -0.5F, -0.5F, 2, 1, 1),
            PartPose.offsetAndRotation(-9, -2, 0.5F, 0, 0, 0.7854F));
        right_arm.addOrReplaceChild("straw_right_down", CubeListBuilder.create().texOffs(120, 66).addBox(-2.5F, -0.5F, -0.5F, 3, 1, 1),
            PartPose.offsetAndRotation(-9, 2, -0.5F, 0, 0, -0.3927F));
        right_arm.addOrReplaceChild("straw_right_front", CubeListBuilder.create().texOffs(0, 69).addBox(-2.5F, -0.5F, -0.5F, 3, 1, 1),
            PartPose.offsetAndRotation(-9, -0.5F, -2, 0, 0, 0.3927F));
        PartDefinition left_leg = body.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(72, 26).addBox(-1.5F, 0, -2, 3, 6, 4)
            .texOffs(0, 39).addBox(-1.5F, 6, -4, 4, 3, 6),
            PartPose.offsetAndRotation(5.5F, 0, 0, 0, 0, -0.1047F));
        left_leg.addOrReplaceChild("straw_left_ankle", CubeListBuilder.create().texOffs(118, 62).addBox(-0.5F, 0, -0.5F, 1, 2, 1),
            PartPose.offsetAndRotation(1.25F, 4.5F, -0.5F, 0, 0, -0.3927F));
        left_leg.addOrReplaceChild("straw_left_shin", CubeListBuilder.create().texOffs(122, 62).addBox(-0.5F, 0, -0.5F, 1, 2, 1),
            PartPose.offsetAndRotation(-0.5F, 4.5F, -2, 0, 0, 0.3927F));
        PartDefinition right_leg = body.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(86, 26).addBox(-1.5F, 0, -2, 3, 6, 4)
            .texOffs(20, 39).addBox(-2.5F, 6, -4, 4, 3, 6),
            PartPose.offsetAndRotation(-5.5F, 0, 0, 0, 0, 0.0873F));
        right_leg.addOrReplaceChild("straw_right_ankle", CubeListBuilder.create().texOffs(0, 66).addBox(-0.5F, 0, -0.5F, 1, 2, 1),
            PartPose.offsetAndRotation(-1.25F, 4.5F, -0.5F, 0, 0, 0.3927F));
        right_leg.addOrReplaceChild("straw_right_shin", CubeListBuilder.create().texOffs(4, 66).addBox(-0.5F, 0, -0.5F, 1, 2, 1),
            PartPose.offsetAndRotation(0.5F, 4.5F, -2, 0, 0, -0.3927F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
