package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Mammoth;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class MammothRenderer extends MobRenderer<Mammoth, LivingEntityRenderState, MammothModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("mammoth"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/mammoth.png");
	/** The model is built cow-sized; this makes it mammoth-sized. Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 1.5F;

	public MammothRenderer(EntityRendererProvider.Context context) {
		super(context, new MammothModel(context.bakeLayer(LAYER)), 1.2F);
	}

	@Override
	protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
		float size = SIZE * state.ageScale; // babies are half size
		poseStack.scale(size, size, size);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}
}
