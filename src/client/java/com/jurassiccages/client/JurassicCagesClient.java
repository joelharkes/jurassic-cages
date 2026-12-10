package com.jurassiccages.client;

import com.jurassiccages.ModContent;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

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
	}
}
