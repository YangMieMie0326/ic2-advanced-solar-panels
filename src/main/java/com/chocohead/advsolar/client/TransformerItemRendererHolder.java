package com.chocohead.advsolar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;

/** Lazy-loaded singleton for the Molecular Transformer item renderer (client-only). */
public final class TransformerItemRendererHolder {
	private static TransformerItemRenderer renderer;

	private TransformerItemRendererHolder() {
	}

	public static TransformerItemRenderer get() {
		if (renderer == null) {
			Minecraft mc = Minecraft.getInstance();
			BlockEntityRenderDispatcher dispatcher = mc.getBlockEntityRenderDispatcher();
			EntityModelSet modelSet = mc.getEntityModels();
			renderer = new TransformerItemRenderer(dispatcher, modelSet);
		}
		return renderer;
	}
}
