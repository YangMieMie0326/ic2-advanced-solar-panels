package com.chocohead.advsolar.client;

import com.chocohead.advsolar.AdvSolarBlocks;
import com.chocohead.advsolar.AdvancedSolarPanels;
import com.chocohead.advsolar.gui.ProgressBars;

import ic2.core.block.tileentity.TileEntityInventory;
import ic2.core.gui.dynamic.DynamicContainer;
import ic2.core.ref.Ic2ScreenHandlers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

/** Client-only setup: registers this addon's custom gauge styles and block-entity renderers. */
@Mod.EventBusSubscriber(modid = AdvancedSolarPanels.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AdvSolarClient {
	private AdvSolarClient() {
	}

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ProgressBars.addStyles();
			installAddonScreen();
		});
	}

	/**
	 * Replaces IC2's default dynamic GUI factory for {@link Ic2ScreenHandlers#DYNAMIC_BE} with
	 * {@link AddonDynamicGui}, which does not paint the shared vanilla-style panel behind the
	 * mod-provided background image.
	 *
	 * <p>{@link MenuScreens#register} throws {@code IllegalStateException} on a duplicate
	 * registration, so the private static screen map is swapped directly via reflection, looking
	 * the map up by its {@link Map} type rather than its (SRG-mapped) field name.
	 */
	@SuppressWarnings("rawtypes")
	private static void installAddonScreen() {
		try {
			Field screensField = null;
			for (Field field : MenuScreens.class.getDeclaredFields()) {
				if (Modifier.isStatic(field.getModifiers()) && Map.class.isAssignableFrom(field.getType())) {
					screensField = field;
					break;
				}
			}
			if (screensField == null) {
				throw new IllegalStateException("Could not locate the MenuScreens screen map");
			}

			screensField.setAccessible(true);
			Map screens = (Map) screensField.get(null);
			ScreenConstructor<DynamicContainer<TileEntityInventory>, AddonDynamicGui> factory = AddonDynamicGui::new;
			screens.put(Ic2ScreenHandlers.DYNAMIC_BE, factory);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Failed to install the addon dynamic GUI", e);
		}
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AdvSolarBlocks.BE_MOLECULAR_TRANSFORMER.get(),
				MolecularTransformerRenderer::new);
	}
}
