package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Mosasaurus;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MosasaurusRenderer extends MobRenderer<Mosasaurus, PrehistoricRenderState, MosasaurusModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("mosasaurus"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/mosasaurus.png");
	/** The model is built smaller; this makes it Mosasaurus-sized (about 7 blocks long). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 2.0F;

	public MosasaurusRenderer(EntityRendererProvider.Context context) {
		super(context, new MosasaurusModel(context.bakeLayer(LAYER)), 1.5F);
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
	public void extractRenderState(Mosasaurus entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return TEXTURE;
	}
}
