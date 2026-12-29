package com.chocohead.advsolar.client;

import ic2.core.block.tileentity.TileEntityInventory;
import ic2.core.gui.dynamic.DynamicContainer;
import ic2.core.gui.dynamic.DynamicGui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Dynamic GUI for this addon's machines.
 *
 * <p>IC2's {@link ic2.core.gui.GuiDefaultBackground} tiles a shared vanilla-style panel texture
 * behind the guidef elements. This addon's GUIs already provide their own full-panel background
 * image from the XML, so that default panel is skipped. Only the mod-provided image, slots,
 * gauges and labels are drawn.
 */
public class AddonDynamicGui extends DynamicGui<TileEntityInventory> {
	public AddonDynamicGui(DynamicContainer<TileEntityInventory> menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void drawBackgroundAndTitle(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
		// Intentionally empty: do not paint IC2's default common-texture panel behind the GUI.
		// The background comes from the <image> element in the machine's guidef XML.
	}
}
