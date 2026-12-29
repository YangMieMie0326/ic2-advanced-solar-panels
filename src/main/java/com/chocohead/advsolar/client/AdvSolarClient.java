package com.chocohead.advsolar.client;

import com.chocohead.advsolar.AdvSolarBlocks;
import com.chocohead.advsolar.AdvancedSolarPanels;
import com.chocohead.advsolar.gui.ProgressBars;

import ic2.core.block.tileentity.TileEntityInventory;
import ic2.core.gui.dynamic.DynamicContainer;
import ic2.core.gui.dynamic.DynamicGui;
import ic2.core.ref.Ic2ScreenHandlers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.MenuType;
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
	 * Swaps the {@link Ic2ScreenHandlers#DYNAMIC_BE} factory for a dispatching one. Only machines
	 * belonging to this addon use {@link AddonDynamicGui} (which skips the shared default panel);
	 * every other machine — including IC2's own dynamic-GUI machines — falls back to the original
	 * {@link DynamicGui}, keeping their default background.
	 *
	 * <p>{@link MenuScreens#register} throws {@code IllegalStateException} on a duplicate
	 * registration, so the private static screen map is swapped directly via reflection, looking
	 * the map up by its {@link Map} type rather than its (SRG-mapped) field name.
	 */
	@SuppressWarnings("unchecked")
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
			Map<MenuType<?>, ScreenConstructor<?, ?>> screens =
					(Map<MenuType<?>, ScreenConstructor<?, ?>>) screensField.get(null);
			ScreenConstructor<DynamicContainer<TileEntityInventory>, AbstractContainerScreen<DynamicContainer<TileEntityInventory>>> factory = (menu, inventory, title) -> {
				if (isAddonMachine(menu.base)) {
					return new AddonDynamicGui(menu, inventory, title);
				}
				return DynamicGui.create(menu, inventory, title);
			};
			screens.put(Ic2ScreenHandlers.DYNAMIC_BE, factory);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Failed to install the addon dynamic GUI", e);
		}
	}

	/** A machine belongs to this addon when its tile entity is in the addon's own package. */
	private static boolean isAddonMachine(TileEntityInventory base) {
		return base != null && base.getClass().getName().startsWith("com.chocohead.advsolar.");
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AdvSolarBlocks.BE_MOLECULAR_TRANSFORMER.get(),
				MolecularTransformerRenderer::new);
	}
}
