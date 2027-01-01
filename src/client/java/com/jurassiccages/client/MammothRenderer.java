package com.jurassiccages.client;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Mammoth;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MammothRenderer extends MobRenderer<Mammoth, PrehistoricRenderState, MammothModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(JurassicCages.id("mammoth"), "main");
	public static final ModelLayerLocation KING_LAYER = new ModelLayerLocation(JurassicCages.id("mammoth_king"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/mammoth.png");
	private static final Identifier KING_TEXTURE = JurassicCages.id("textures/entity/mammoth_king.png");
	/** The model is built cow-sized; this makes it mammoth-sized. Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 1.5F;

	private final Identifier texture;

	private MammothRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture) {
		super(context, new MammothModel(context.bakeLayer(layer)), 1.2F);
		this.texture = texture;
	}

	public MammothRenderer(EntityRendererProvider.Context context) {
		this(context, LAYER, TEXTURE);
	}

	/** The king looks the same, in other colors and with a crown. */
	public static MammothRenderer king(EntityRendererProvider.Context context) {
		return new MammothRenderer(context, KING_LAYER, KING_TEXTURE);
	}

	@Override
	protected void scale(PrehistoricRenderState state, PoseStack poseStack) {
		float size = SIZE * state.ageScale; // babies are half size
		poseStack.scale(size, size, size);
	}

	@Override
	public PrehistoricRenderState createRenderState() {
		return new PrehistoricRenderState();
	}

	@Override
	public void extractRenderState(Mammoth entity, PrehistoricRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.aggressive = entity.isAggressive();
	}

	@Override
	public Identifier getTextureLocation(PrehistoricRenderState state) {
		return this.texture;
	}
}
