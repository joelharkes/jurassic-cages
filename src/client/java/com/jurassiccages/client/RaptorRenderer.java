package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Raptor;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RaptorRenderer extends MobRenderer<Raptor, PrehistoricRenderState, RaptorModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("raptor"), "main");
	public static final ModelLayerLocation KING_LAYER = new ModelLayerLocation(JurassicCages.id("raptor_king"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/raptor.png");
	private static final Identifier KING_TEXTURE = JurassicCages.id("textures/entity/raptor_king.png");
	/** The model is built full size (about 1.6 blocks tall). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 1.0F;

	private final Identifier texture;

	private RaptorRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture) {
		super(context, new RaptorModel(context.bakeLayer(layer)), 0.5F);
		this.texture = texture;
	}

	public RaptorRenderer(EntityRendererProvider.Context context) {
		this(context, LAYER, TEXTURE);
	}

	/** The king looks the same, in other colors and with a crown. */
	public static RaptorRenderer king(EntityRendererProvider.Context context) {
		return new RaptorRenderer(context, KING_LAYER, KING_TEXTURE);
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
	public void extractRenderState(Raptor entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return this.texture;
	}
}
