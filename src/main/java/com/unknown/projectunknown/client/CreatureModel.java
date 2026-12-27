package com.unknown.projectunknown.client;

import com.unknown.projectunknown.ProjectUnknown;
import com.unknown.projectunknown.entity.CreatureEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Detailed, animated creature: long limbs, articulated jaw, fingers and claws. */
public class CreatureModel<T extends CreatureEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ProjectUnknown.MODID, "creature"), "main");

    private final ModelPart root, head, jaw, body, chest, leftArm, rightArm,
            leftForearm, rightForearm, leftLeg, rightLeg, leftHand, rightHand;

    public CreatureModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        jaw = head.getChild("jaw");
        body = root.getChild("body");
        chest = body.getChild("chest");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftForearm = leftArm.getChild("forearm");
        rightForearm = rightArm.getChild("forearm");
        leftHand = leftForearm.getChild("hand");
        rightHand = rightForearm.getChild("hand");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();

        PartDefinition head = r.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4F, -8F, -3.5F, 8F, 8F, 7F)
                .texOffs(30, 0).addBox(-3.5F, -5F, -4.5F, 7F, 4F, 2F)
                .texOffs(48, 0).addBox(-4.5F, -7F, -2F, 1F, 5F, 4F)
                .texOffs(48, 0).addBox(3.5F, -7F, -2F, 1F, 5F, 4F),
                PartPose.offset(0F, -8F, -1F));

        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(30, 8).addBox(-3.5F, -1F, -5F, 7F, 2F, 5F)
                .texOffs(56, 8).addBox(-3F, -2F, -4.5F, 1F, 2F, 1F)
                .texOffs(56, 8).addBox(2F, -2F, -4.5F, 1F, 2F, 1F),
                PartPose.offset(0F, -0.5F, -0.5F));

        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-4F, -1F, -2.5F, 8F, 13F, 5F)
                .texOffs(28, 24).addBox(-3F, 7F, -3F, 6F, 5F, 6F)
                .texOffs(52, 24).addBox(-4.5F, 1F, -2F, 1F, 8F, 4F)
                .texOffs(52, 24).addBox(3.5F, 1F, -2F, 1F, 8F, 4F),
                PartPose.offset(0F, -7F, 1F));
        body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-3F, 0F, -3.2F, 6F, 7F, 1F)
                .texOffs(76, 9).addBox(-2F, 2F, -3.5F, 4F, 4F, 1F),
                PartPose.ZERO);

        addArm(r, "left_arm", true);
        addArm(r, "right_arm", false);

        r.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2F, 0F, -2F, 4F, 14F, 4F)
                .texOffs(18, 48).addBox(-2.5F, 11F, -3.5F, 5F, 4F, 7F),
                PartPose.offset(2.2F, 5F, 1F));
        r.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2F, 0F, -2F, 4F, 14F, 4F)
                .texOffs(18, 48).addBox(-2.5F, 11F, -3.5F, 5F, 4F, 7F),
                PartPose.offset(-2.2F, 5F, 1F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addArm(PartDefinition root, String name, boolean left) {
        float side = left ? 1F : -1F;
        PartDefinition arm = root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(38, 42).addBox(-2F, 0F, -2F, 4F, 11F, 4F)
                .texOffs(54, 42).addBox(-2.2F, 8F, -2.2F, 4F, 8F, 4F),
                PartPose.offset(side * 4.5F, -6F, 0F));
        PartDefinition forearm = arm.addOrReplaceChild("forearm", CubeListBuilder.create()
                .texOffs(70, 42).addBox(-1.8F, 0F, -1.8F, 3.6F, 8F, 3.6F),
                PartPose.offset(0F, 14F, 0F));
        PartDefinition hand = forearm.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(86, 42).addBox(-2F, 0F, -1.5F, 4F, 3F, 3F),
                PartPose.offset(0F, 7F, -0.2F));
        // Four long fingers with hooked black claws, mirrored by arm placement.
        for (int i = 0; i < 4; i++) {
            float x = -1.5F + i;
            hand.addOrReplaceChild("finger" + i, CubeListBuilder.create()
                    .texOffs(100, 42).addBox(-0.45F, 0F, -0.45F, 0.9F, 4.2F, 0.9F)
                    .texOffs(108, 42).addBox(-0.35F, 3.2F, -0.65F, 0.7F, 2F, 0.7F),
                    PartPose.offset(x, 2.2F, -0.1F));
        }
        hand.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(100, 52).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F),
                PartPose.offset(left ? -2F : 2F, 0.5F, 0F));
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float walk = Mth.cos(limbSwing * 0.72F) * limbSwingAmount;
        boolean crawling = entity.isCrouching();
        boolean running = entity.isSprinting() && !crawling;
        float speed = running ? 1.65F : 1F;

        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD + (crawling ? 0.28F : 0F)
                + Mth.sin(ageInTicks * 0.075F) * 0.045F;
        jaw.xRot = 0.08F + Mth.sin(ageInTicks * 0.22F) * 0.10F
                + (entity.getTarget() != null ? 0.48F + Mth.sin(ageInTicks * 0.55F) * 0.12F : 0F);

        body.xRot = crawling ? 0.95F : (running ? 0.42F : 0.16F);
        body.zRot = Mth.sin(ageInTicks * 0.09F) * 0.035F;
        chest.xRot = Mth.sin(ageInTicks * 0.13F) * 0.035F;

        leftArm.xRot = (crawling ? -1.55F : -0.35F) + walk * 1.05F * speed;
        rightArm.xRot = (crawling ? -1.55F : -0.35F) - walk * 1.05F * speed;
        leftArm.zRot = crawling ? -0.22F : 0.08F;
        rightArm.zRot = crawling ? 0.22F : -0.08F;
        leftForearm.xRot = crawling ? -0.55F : 0.18F + Math.max(0F, walk) * 0.25F;
        rightForearm.xRot = crawling ? -0.55F : 0.18F + Math.max(0F, -walk) * 0.25F;
        leftHand.xRot = rightHand.xRot = crawling ? -0.25F : 0.12F;

        leftLeg.xRot = crawling ? -0.45F + walk * 0.35F : walk * 0.72F * speed;
        rightLeg.xRot = crawling ? -0.45F - walk * 0.35F : -walk * 0.72F * speed;
        leftLeg.zRot = crawling ? -0.18F : 0F;
        rightLeg.zRot = crawling ? 0.18F : 0F;
    }
}
