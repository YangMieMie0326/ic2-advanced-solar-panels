package com.chocohead.advsolar.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Custom render types for the molecular transformer's glass work zone and
 * floating core.
 *
 * <p>In the 1.20.1 buffered pipeline the body/glass geometry submits first.
 * Keeping the core on a standard {@code LEQUAL} depth test while the glass
 * writes depth clips the inner glow away; conversely disabling the depth test
 * lets the glow punch through the glass/body and reads as if it were drawn on
 * top of the glass. The correct split: the translucent glass work zone does
 * <em>not</em> write depth, so the core behind it passes the depth test, while
 * the core itself still keeps the {@code LEQUAL} test and stays occluded by
 * opaque body parts and terrain.</p>
 *
 * <p>The protected state shards live on {@link RenderStateShard}; extending
 * {@link RenderType} makes them accessible from this package.</p>
 */
public abstract class CoreGlowRenderType extends RenderType {
	private CoreGlowRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int size,
			boolean outline, boolean sortOnUpload, Runnable onEnable, Runnable onDisable) {
		super(name, format, mode, size, outline, sortOnUpload, onEnable, onDisable);
	}

	/** Translucent glass work zone: alpha blended, depth test on, but depth buffer not written. */
	public static RenderType glassTranslucent(ResourceLocation texture) {
		RenderType.CompositeState state = RenderType.CompositeState.builder()
				.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setDepthTestState(LEQUAL_DEPTH_TEST)
				.setCullState(NO_CULL)
				.setLightmapState(LIGHTMAP)
				.setOverlayState(NO_OVERLAY)
				.setWriteMaskState(COLOR_WRITE)
				.createCompositeState(true);
		return RenderType.create("molecular_glass_translucent", DefaultVertexFormat.NEW_ENTITY,
				VertexFormat.Mode.QUADS, 256, true, false, state);
	}

	/** Additive glow layer (the original plazma pass: SRC_ALPHA / ONE). */
	public static RenderType coreAdditive(ResourceLocation texture) {
		RenderType.CompositeState state = RenderType.CompositeState.builder()
				.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
				.setTransparencyState(ADDITIVE_TRANSPARENCY)
				.setDepthTestState(LEQUAL_DEPTH_TEST)
				.setCullState(NO_CULL)
				.setLightmapState(LIGHTMAP)
				.setOverlayState(NO_OVERLAY)
				.setWriteMaskState(COLOR_WRITE)
				.createCompositeState(true);
		return RenderType.create("molecular_core_additive", DefaultVertexFormat.NEW_ENTITY,
				VertexFormat.Mode.QUADS, 256, true, false, state);
	}

}
