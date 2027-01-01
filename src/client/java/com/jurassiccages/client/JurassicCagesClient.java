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
		// The dino kings.
		ModelLayerRegistry.registerModelLayer(TRexRenderer.KING_LAYER, TRexModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.TREX_KING, TRexRenderer::king);
		ModelLayerRegistry.registerModelLayer(RaptorRenderer.KING_LAYER, RaptorModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.RAPTOR_KING, RaptorRenderer::king);
		ModelLayerRegistry.registerModelLayer(TriceratopsRenderer.KING_LAYER, TriceratopsModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.TRICERATOPS_KING, TriceratopsRenderer::king);
		ModelLayerRegistry.registerModelLayer(MammothRenderer.KING_LAYER, MammothModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.MAMMOTH_KING, MammothRenderer::king);
		ModelLayerRegistry.registerModelLayer(SpinosaurusRenderer.KING_LAYER, SpinosaurusModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.SPINOSAURUS_KING, SpinosaurusRenderer::king);
		ModelLayerRegistry.registerModelLayer(MosasaurusRenderer.KING_LAYER, MosasaurusModel::createKingLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.MOSASAURUS_KING, MosasaurusRenderer::king);
		// A flying dart looks like the Sleeping Dart item.
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModContent.SLEEPING_DART_ENTITY, ThrownItemRenderer::new);
	}
}
