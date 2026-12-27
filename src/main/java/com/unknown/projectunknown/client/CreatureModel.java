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

public class CreatureModel<T extends CreatureEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ProjectUnknown.MODID, "creature"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public CreatureModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -8.0F, -3.0F, 7.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 11.0F, 4.0F)
                .texOffs(24, 16).addBox(-3.0F, 8.0F, -2.5F, 6.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F));

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.0F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F)
                .texOffs(40, 18).addBox(-1.0F, 12.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(4.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-2.0F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F)
                .texOffs(40, 18).addBox(-3.0F, 12.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-4.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1.5F, 0.0F, -1.8F, 3.0F, 11.0F, 4.0F)
                .texOffs(16, 32).addBox(-2.0F, 9.0F, -3.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1.5F, 0.0F, -1.8F, 3.0F, 11.0F, 4.0F)
                .texOffs(16, 32).addBox(-2.0F, 9.0F, -3.0F, 4.0F, 3.0F, 6.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() { return root; }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F);
        float walk = Mth.cos(limbSwing * 0.72F) * limbSwingAmount;
        leftArm.xRot = -0.65F + walk * 0.8F;
        rightArm.xRot = -0.65F - walk * 0.8F;
        leftLeg.xRot = walk * 0.65F;
        rightLeg.xRot = -walk * 0.65F;
        body.xRot = 0.18F + Mth.sin(ageInTicks * 0.08F) * 0.035F;
        head.zRot = Mth.sin(ageInTicks * 0.06F) * 0.025F;
    }
}
