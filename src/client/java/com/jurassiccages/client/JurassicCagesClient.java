package com.jurassiccages.client;

import com.jurassiccages.ModContent;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class JurassicCagesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(MammothRenderer.LAYER, MammothModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.MAMMOTH, MammothRenderer::new);
		ModelLayerRegistry.registerModelLayer(TRexRenderer.LAYER, TRexModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.TREX, TRexRenderer::new);
		ModelLayerRegistry.registerModelLayer(TriceratopsRenderer.LAYER, TriceratopsModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.TRICERATOPS, TriceratopsRenderer::new);
		ModelLayerRegistry.registerModelLayer(RaptorRenderer.LAYER, RaptorModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.RAPTOR, RaptorRenderer::new);
		ModelLayerRegistry.registerModelLayer(SpinosaurusRenderer.LAYER, SpinosaurusModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.SPINOSAURUS, SpinosaurusRenderer::new);
		ModelLayerRegistry.registerModelLayer(MosasaurusRenderer.LAYER, MosasaurusModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.MOSASAURUS, MosasaurusRenderer::new);
		// A flying dart looks like the Sleeping Dart item.
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.SLEEPING_DART_ENTITY, ThrownItemRenderer::new);
	}
}
