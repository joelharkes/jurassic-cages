package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Triceratops;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class TriceratopsRenderer extends MobRenderer<Triceratops, PrehistoricRenderState, TriceratopsModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("triceratops"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/triceratops.png");
	/** The model is built smaller; this makes it Triceratops-sized (about 2.4 blocks tall). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 1.5F;

	public TriceratopsRenderer(EntityRendererProvider.Context context) {
		super(context, new TriceratopsModel(context.bakeLayer(LAYER)), 1.2F);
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
	public void extractRenderState(Triceratops entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return TEXTURE;
	}
}
