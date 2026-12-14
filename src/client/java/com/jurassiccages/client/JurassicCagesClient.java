package com.jurassiccages.client;

import com.jurassiccages.ModContent;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class JurassicCagesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(MammothRenderer.LAYER, MammothModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.MAMMOTH, MammothRenderer::new);
		ModelLayerRegistry.registerModelLayer(TRexRenderer.LAYER, TRexModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.TREX, TRexRenderer::new);
		ModelLayerRegistry.registerModelLayer(TriceratopsRenderer.LAYER, TriceratopsModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.TRICERATOPS, TriceratopsRenderer::new);
		ModelLayerRegistry.registerModelLayer(RaptorRenderer.LAYER, RaptorModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.RAPTOR, RaptorRenderer::new);
		ModelLayerRegistry.registerModelLayer(SpinosaurusRenderer.LAYER, SpinosaurusModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.SPINOSAURUS, SpinosaurusRenderer::new);
		ModelLayerRegistry.registerModelLayer(MosasaurusRenderer.LAYER, MosasaurusModel::createBodyLayer);
		EntityRendererRegistry.register(ModContent.MOSASAURUS, MosasaurusRenderer::new);
		// A flying dart looks like the Sleeping Dart item.
		EntityRendererRegistry.register(ModContent.SLEEPING_DART_ENTITY, ThrownItemRenderer::new);
	}
}
