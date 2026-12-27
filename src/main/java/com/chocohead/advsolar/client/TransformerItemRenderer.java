package com.chocohead.advsolar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Item-level renderer for the Molecular Transformer, so the BER model also shows up in the
 * inventory / hand. Vanilla's {@code BlockEntityWithoutLevelRenderer} only handles a hard-coded
 * set of blocks (chests, banners, beds, shulker boxes...); third-party machines need their own
 * implementation wired through {@code IClientItemExtensions#getCustomRenderer()}.
 */
public class TransformerItemRenderer extends BlockEntityWithoutLevelRenderer {
	private final TransformerModel model;

	public TransformerItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
		super(dispatcher, modelSet);
		this.model = TransformerModel.create();
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
			MultiBufferSource bufferSource, int light, int overlay) {
		pose.pushPose();
		// The item pipeline applies a global (-0.5,-0.5,-0.5) centering after the display transform,
		// so the model must be laid out in the [0,1] block space exactly like the world BER:
		// translate to the block centre first, then flip X.
		pose.translate(0.5F, 0.5F, 0.5F);
		pose.mulPose(Axis.XP.rotationDegrees(180.0F));

		model.opaque.render(pose,
				bufferSource.getBuffer(RenderType.entityCutout(TransformerModel.MODEL_TEXTURE)), light, overlay);
		model.workZone.render(pose,
				bufferSource.getBuffer(CoreGlowRenderType.glassTranslucent(TransformerModel.MODEL_TEXTURE)), light, overlay);

		pose.popPose();
	}
}
