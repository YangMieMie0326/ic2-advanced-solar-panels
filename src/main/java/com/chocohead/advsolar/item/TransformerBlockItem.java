package com.chocohead.advsolar.item;

import com.chocohead.advsolar.client.TransformerItemRendererHolder;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * BlockItem for the Molecular Transformer. Wires the shared BER model into the inventory/hand
 * via a custom {@link IClientItemExtensions#getCustomRenderer()} implementation; vanilla only
 * routes a hard-coded set of blocks through its item-level BE renderer.
 */
public class TransformerBlockItem extends BlockItem {
	public TransformerBlockItem(Block block, Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new IClientItemExtensions() {
			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				return TransformerItemRendererHolder.get();
			}
		});
	}
}
