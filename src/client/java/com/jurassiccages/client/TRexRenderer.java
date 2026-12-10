package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.TRex;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class TRexRenderer extends MobRenderer<TRex, PrehistoricRenderState, TRexModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("trex"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/trex.png");
	/** The model is built smaller; this makes it T-Rex-sized (about 5 blocks tall). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 2.33F;

	public TRexRenderer(EntityRendererProvider.Context context) {
		super(context, new TRexModel(context.bakeLayer(LAYER)), 2.0F);
	}

	@Override
	protected void scale(PrehistoricRenderState state, PoseStack poseStack) {
		float size = SIZE * state.ageScale;
		poseStack.scale(size, size, size);
	}

	@Override
	public PrehistoricRenderState createRenderState() {
		return new PrehistoricRenderState();
	}

	@Override
	public void extractRenderState(TRex entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return TEXTURE;
	}
}
