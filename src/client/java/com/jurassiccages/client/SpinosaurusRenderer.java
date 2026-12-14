package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Spinosaurus;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class SpinosaurusRenderer extends MobRenderer<Spinosaurus, PrehistoricRenderState, SpinosaurusModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("spinosaurus"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/spinosaurus.png");
	/** The model is built smaller; this makes it Spinosaurus-sized (about 8.5 blocks tall with the sail). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 2.6F;

	public SpinosaurusRenderer(EntityRendererProvider.Context context) {
		super(context, new SpinosaurusModel(context.bakeLayer(LAYER)), 2.2F);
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
	public void extractRenderState(Spinosaurus entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return TEXTURE;
	}
}
