package com.example.friendlycreepers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TamedCreeperRenderer extends MobRenderer<TamedCreeper, TamedCreeperModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/creeper/creeper.png");

    public TamedCreeperRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new TamedCreeperModel(ctx.bakeLayer(TamedCreeperModel.LAYER)), 0.5F);
    }

    @Override
    protected void scale(TamedCreeper creeper, PoseStack poseStack, float partialTick) {
        float s = creeper.isBaby() ? 0.5F : 1.0F;
        poseStack.scale(s, s, s);
    }

    @Override
    public ResourceLocation getTextureLocation(TamedCreeper creeper) {
        return TEXTURE;
    }
}
