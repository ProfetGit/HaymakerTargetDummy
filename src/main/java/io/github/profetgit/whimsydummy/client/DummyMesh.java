package io.github.profetgit.whimsydummy.client;

import java.util.EnumSet;
import net.minecraft.core.Direction;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Copied from dev/art/out/DummyMesh.java.txt (dev/art/export.py); change the model there, not here. */
final class DummyMesh {
    private DummyMesh() {}

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition post = root.addOrReplaceChild("post", CubeListBuilder.create()
            .texOffs(80, 27).addBox(-5, -2, -5, 10, 2, 10),
            PartPose.offset(0, 24, 0));
        PartDefinition rootBone = root.addOrReplaceChild("root", CubeListBuilder.create(),
            PartPose.offset(0, 22, 0));
        rootBone.addOrReplaceChild("stub", CubeListBuilder.create().texOffs(218, 27).addBox(-2, -6, -2, 4, 6, 4),
            PartPose.ZERO);
        PartDefinition body = rootBone.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(146, 27).addBox(-5, 0, -5, 10, 1, 10)
            .texOffs(0, 0).addBox(-7, -12, -8, 14, 12, 15)
            .texOffs(120, 27).addBox(-6, -11, 7, 12, 10, 1)
            .texOffs(112, 41).addBox(-4, -9, 8, 8, 6, 1)
            .texOffs(58, 0).addBox(7, -11, -7, 1, 10, 14)
            .texOffs(88, 0).addBox(-8, -11, -7, 1, 10, 14)
            .texOffs(118, 0).addBox(8, -10, -6, 1, 8, 12)
            .texOffs(144, 0).addBox(-9, -10, -6, 1, 8, 12)
            .texOffs(210, 0).addBox(9, -9, -4, 1, 6, 8)
            .texOffs(228, 0).addBox(-10, -9, -4, 1, 6, 8)
            .texOffs(36, 27).addBox(-5, -13, -6, 10, 1, 12)
            .texOffs(186, 27).addBox(-4, -15, -4, 8, 2, 8)
            .texOffs(32, 50).addBox(-5, -15, -5, 3, 2, 1)
            .texOffs(0, 50).addBox(-5, -14, -7, 1, 3, 1),
            PartPose.offset(0, -6, 0));
        body.addOrReplaceChild("straw_s0", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(9.5F, -5, 3, -0.4363F, 0, 1.1345F));
        body.addOrReplaceChild("straw_s1", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-9.5F, -7, -2, 0.3491F, 0, -1.3090F));
        body.addOrReplaceChild("straw_s2", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-3, -9.5F, 8, -1.1345F, 0, -0.2618F));
        body.addOrReplaceChild("straw_n0", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(4, -13.5F, -2, 0.4363F, 0, 1.2217F));
        body.addOrReplaceChild("straw_n1", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-4, -13.5F, -2, 0.3491F, 0, -1.3090F));
        body.addOrReplaceChild("straw_n2", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(4, -13.5F, 2, -0.4363F, 0, 1.3963F));
        body.addOrReplaceChild("straw_n3", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-4, -13.5F, 2, -0.3491F, 0, -1.1345F));
        body.addOrReplaceChild("straw_n4", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-2, -14, -4, 1.2217F, 0, -0.6109F));
        body.addOrReplaceChild("straw_h0", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(6, -0.5F, -4, 0.2618F, 0, 2.4435F));
        body.addOrReplaceChild("straw_h1", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-6, -0.5F, 3, -0.2618F, 0, -2.4435F));
        body.addOrReplaceChild("straw_h2", CubeListBuilder.create().texOffs(32, 64).addBox(-2.5F, -3, 0, 5, 3, 0, EnumSet.of(Direction.NORTH)).texOffs(32, 59).addBox(0, -3, -2.5F, 0, 3, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(2, 0, -6, 0.6981F, 0, 2.7925F));
        body.addOrReplaceChild("straw_h3", CubeListBuilder.create().texOffs(32, 64).addBox(-2.5F, -3, 0, 5, 3, 0, EnumSet.of(Direction.NORTH)).texOffs(32, 59).addBox(0, -3, -2.5F, 0, 3, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-4, 0, -6, 0.6981F, 0, -2.6180F));
        body.addOrReplaceChild("straw_h4", CubeListBuilder.create().texOffs(32, 64).addBox(-2.5F, -3, 0, 5, 3, 0, EnumSet.of(Direction.NORTH)).texOffs(32, 59).addBox(0, -3, -2.5F, 0, 3, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-2, 0, 6, -0.6981F, 0, -2.7925F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 41).addBox(-4, -2, -4, 8, 1, 8)
            .texOffs(170, 0).addBox(-5, -10, -5, 10, 8, 10)
            .texOffs(0, 27).addBox(5, -9, -4, 1, 6, 8)
            .texOffs(18, 27).addBox(-6, -9, -4, 1, 6, 8)
            .texOffs(32, 41).addBox(-4, -11, -4, 8, 1, 8)
            .texOffs(130, 41).addBox(-3, -12, -3, 6, 1, 6)
            .texOffs(190, 41).addBox(-2, -13, -2, 4, 1, 4),
            PartPose.offset(0, -14, 0));
        head.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(186, 27).addBox(-3, -2, -3, 6, 3, 6),
            PartPose.ZERO);
        PartDefinition tuft = head.addOrReplaceChild("tuft", CubeListBuilder.create(),
            PartPose.offset(0, -13, 0));
        tuft.addOrReplaceChild("straw_t0", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(0, 0, 0, -0.2094F, 0, -0.1571F));
        tuft.addOrReplaceChild("straw_t1", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(1, 0, -1, 0.3142F, 0, 0.6632F));
        tuft.addOrReplaceChild("straw_t2", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-1, 0, 0, -0.1047F, 0, -0.9599F));
        tuft.addOrReplaceChild("straw_t3", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(1, 0, 1, -0.4189F, 0, 1.0123F));
        tuft.addOrReplaceChild("straw_t4", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-1, 0, -1, 0.7330F, 0, -0.4538F));
        tuft.addOrReplaceChild("straw_t5", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(1.5F, 0.5F, 0, -0.2443F, 0, 1.8850F));
        tuft.addOrReplaceChild("straw_t6", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -4, 0, 5, 4, 0, EnumSet.of(Direction.NORTH)).texOffs(48, 59).addBox(0, -4, -2.5F, 0, 4, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-1.5F, 0.5F, 1, -0.3491F, 0, -2.0595F));
        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(64, 41).addBox(1, -2, -2, 2, 4, 4)
            .texOffs(154, 41).addBox(3, -1.5F, -1.5F, 4, 3, 3)
            .texOffs(76, 41).addBox(7, -2, -2, 2, 4, 4),
            PartPose.offsetAndRotation(8, -9, 0, 0, 0, -0.2094F));
        left_arm.addOrReplaceChild("straw_left_up", CubeListBuilder.create().texOffs(80, 64).addBox(-2.5F, -6, 0, 5, 6, 0, EnumSet.of(Direction.NORTH)).texOffs(80, 59).addBox(0, -6, -2.5F, 0, 6, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(2, -1.5F, 1, 0, 0, 0.8727F));
        left_arm.addOrReplaceChild("straw_left_dn", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(2, 1.5F, -1, 0, 0, 2.2340F));
        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(88, 41).addBox(-3, -2, -2, 2, 4, 4)
            .texOffs(168, 41).addBox(-7, -1.5F, -1.5F, 4, 3, 3)
            .texOffs(100, 41).addBox(-9, -2, -2, 2, 4, 4),
            PartPose.offsetAndRotation(-8, -9, 0, 0, 0, 0.2094F));
        right_arm.addOrReplaceChild("straw_right_up", CubeListBuilder.create().texOffs(80, 64).addBox(-2.5F, -6, 0, 5, 6, 0, EnumSet.of(Direction.NORTH)).texOffs(80, 59).addBox(0, -6, -2.5F, 0, 6, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-2, -1.5F, 1, 0, 0, -0.8727F));
        right_arm.addOrReplaceChild("straw_right_dn", CubeListBuilder.create().texOffs(64, 64).addBox(-2.5F, -5, 0, 5, 5, 0, EnumSet.of(Direction.NORTH)).texOffs(64, 59).addBox(0, -5, -2.5F, 0, 5, 5, EnumSet.of(Direction.EAST)),
            PartPose.offsetAndRotation(-2, 1.5F, -1, 0, 0, -2.2340F));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
