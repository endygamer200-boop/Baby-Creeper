package com.example.friendlycreepers;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Modelo de creeper con dos cabezas: la normal y una más grande para el bebé. */
public class TamedCreeperModel extends HierarchicalModel<TamedCreeper> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(FriendlyCreepers.MODID, "tamed_creeper"), "main");

    /** Cuánto "engorda" la cabeza del bebé (0 = igual que el adulto; 1.5 = bien grande). */
    private static final float BABY_HEAD_GROWTH = 1.5F;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart babyHead;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public TamedCreeperModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.babyHead = root.getChild("baby_head");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();

        p.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        p.addOrReplaceChild("baby_head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                        new CubeDeformation(BABY_HEAD_GROWTH)),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        p.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F);
        p.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 18.0F, 4.0F));
        p.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 18.0F, 4.0F));
        p.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0F, 18.0F, -4.0F));
        p.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0F, 18.0F, -4.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(TamedCreeper entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        boolean baby = entity.isBaby();
        this.head.visible = !baby;
        this.babyHead.visible = baby;

        ModelPart h = baby ? this.babyHead : this.head;
        h.yRot = netHeadYaw * ((float) Math.PI / 180F);
        h.xRot = headPitch * ((float) Math.PI / 180F);

        float a = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        float b = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.rightHindLeg.xRot = a;
        this.leftHindLeg.xRot = b;
        this.rightFrontLeg.xRot = b;
        this.leftFrontLeg.xRot = a;
    }
}
