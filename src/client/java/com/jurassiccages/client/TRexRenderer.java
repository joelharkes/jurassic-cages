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
	public static final ModelLayerLocation KING_LAYER = new ModelLayerLocation(JurassicCages.id("trex_king"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/trex.png");
	private static final Identifier KING_TEXTURE = JurassicCages.id("textures/entity/trex_king.png");
	/** The model is built smaller; this makes it T-Rex-sized (about 5 blocks tall). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 2.33F;

	private final Identifier texture;

	private TRexRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture) {
		super(context, new TRexModel(context.bakeLayer(layer)), 2.0F);
		this.texture = texture;
	}

	public TRexRenderer(EntityRendererProvider.Context context) {
		this(context, LAYER, TEXTURE);
	}

	/** The king looks the same, in other colors and with a crown. */
	public static TRexRenderer king(EntityRendererProvider.Context context) {
		return new TRexRenderer(context, KING_LAYER, KING_TEXTURE);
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
		return this.texture;
	}
}
