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
	public static final ModelLayerLocation KING_LAYER = new ModelLayerLocation(JurassicCages.id("triceratops_king"), "main");
	private static final Identifier TEXTURE = JurassicCages.id("textures/entity/triceratops.png");
	private static final Identifier KING_TEXTURE = JurassicCages.id("textures/entity/triceratops_king.png");
	/** The model is built smaller; this makes it Triceratops-sized (about 2.4 blocks tall). Keep in step with the hitbox in ModContent. */
	private static final float SIZE = 1.5F;

	private final Identifier texture;

	private TriceratopsRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture) {
		super(context, new TriceratopsModel(context.bakeLayer(layer)), 1.2F);
		this.texture = texture;
	}

	public TriceratopsRenderer(EntityRendererProvider.Context context) {
		this(context, LAYER, TEXTURE);
	}

	/** The king looks the same, in other colors and with a crown. */
	public static TriceratopsRenderer king(EntityRendererProvider.Context context) {
		return new TriceratopsRenderer(context, KING_LAYER, KING_TEXTURE);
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
		return this.texture;
	}
}
