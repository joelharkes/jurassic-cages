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
	public static final ModelLayerLocation KING_LAYER = new ModelLayerLocation(JurassicCages.id("mosasaurus_king"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/mosasaurus.png");
	private static final Identifier KING_TEXTURE = JurassicCages.id("textures/entity/mosasaurus_king.png");
	/** The model is built smaller; this makes it Mosasaurus-sized (about 7 blocks long). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 2.0F;

	private final Identifier texture;

	private MosasaurusRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture) {
		super(context, new MosasaurusModel(context.bakeLayer(layer)), 1.5F);
		this.texture = texture;
	}

	public MosasaurusRenderer(EntityRendererProvider.Context context) {
		this(context, LAYER, TEXTURE);
	}

	/** The king looks the same, in other colors and with a crown. */
	public static MosasaurusRenderer king(EntityRendererProvider.Context context) {
		return new MosasaurusRenderer(context, KING_LAYER, KING_TEXTURE);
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
		return this.texture;
	}
}
