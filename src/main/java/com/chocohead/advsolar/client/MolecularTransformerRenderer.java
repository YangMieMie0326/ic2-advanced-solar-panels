package com.chocohead.advsolar.client;

import com.chocohead.advsolar.AdvancedSolarPanels;
import com.chocohead.advsolar.te.TileEntityMolecularTransformer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * BlockEntityRenderer for the Molecular Transformer. Geometry lives in {@link TransformerModel},
 * shared with the item-level renderer. The opaque body is drawn first through a cutout pass, then
 * the translucent glass work zone through an alpha-blended translucent pass (mirroring the 1.12.2
 * original, which rendered the work zone separately with SRC_ALPHA/ONE_MINUS_SRC_ALPHA).
 */
public class MolecularTransformerRenderer implements BlockEntityRenderer<TileEntityMolecularTransformer> {
	private static final ResourceLocation PLAZMA_TEXTURE = ResourceLocation.fromNamespaceAndPath(
			AdvancedSolarPanels.MODID, "textures/models/plazma.png");
	private static final ResourceLocation PARTICLES_TEXTURE = ResourceLocation.fromNamespaceAndPath(
			AdvancedSolarPanels.MODID, "textures/models/particles.png");

	private final TransformerModel model;

	public MolecularTransformerRenderer(BlockEntityRendererProvider.Context context) {
		this.model = TransformerModel.create();
	}

	@Override
	public void render(TileEntityMolecularTransformer be, float partialTick, PoseStack matrices,
			MultiBufferSource bufferSource, int light, int overlay) {
		matrices.pushPose();
		// Centre the model on the block (model geometry is built around the origin).
		matrices.translate(0.5F, 0.5F, 0.5F);
		matrices.mulPose(Axis.XP.rotationDegrees(180.0F));

		// The in-world machine is lit by ambient light and looks darker than the held model;
		// render the body at full brightness so it matches the inventory/hand appearance.
		int brightLight = 0xF000F0;

		model.opaque.render(matrices,
				bufferSource.getBuffer(RenderType.entityCutout(TransformerModel.MODEL_TEXTURE)), brightLight, overlay);
		model.workZone.render(matrices,
				bufferSource.getBuffer(CoreGlowRenderType.glassTranslucent(TransformerModel.MODEL_TEXTURE)), brightLight, overlay);

		matrices.popPose();

		if (be.getActive() && be.getLevel() != null) {
			renderActiveCore(be, matrices, bufferSource, brightLight, overlay);
		}
	}

	private void renderActiveCore(TileEntityMolecularTransformer be, PoseStack matrices,
			MultiBufferSource bufferSource, int light, int overlay) {
		long time = be.getLevel().getGameTime();

		matrices.pushPose();
		matrices.translate(0.5F, 0.5F, 0.5F);
		matrices.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());

		int plazmaPhase = (int) (time % 16);
		VertexConsumer plazmaBuffer = bufferSource.getBuffer(CoreGlowRenderType.coreAdditive(PLAZMA_TEXTURE));
		// Additive glow is submitted twice so the stacked contribution roughly doubles
		// the original single-pass brightness; tinted near-white to lift the core.
		renderBillboard(matrices, plazmaBuffer, light, overlay, 4, plazmaPhase, 0.35F, 255, 255, 255, 255);
		renderBillboard(matrices, plazmaBuffer, light, overlay, 4, plazmaPhase, 0.35F, 255, 255, 255, 255);

		int particlePhase = (int) ((time + 24) % 64);
		float particleScale = 0.4F + (float) Math.sin(time / 10.0F) * 0.1F;
		// Particle halo uses the same additive blend as the plazma core so its
		// brightness matches the core; tinted a dimmer pale cyan so it does not wash out white.
		renderBillboard(matrices, bufferSource.getBuffer(CoreGlowRenderType.coreAdditive(PARTICLES_TEXTURE)),
				light, overlay, 8, particlePhase, particleScale, 180, 220, 220, 255);

		matrices.popPose();
	}

	private static void renderBillboard(PoseStack matrices, VertexConsumer buffer, int light, int overlay,
			int grid, int phase, float scale, int red, int green, int blue, int alpha) {
		Matrix4f positionMatrix = matrices.last().pose();
		Matrix3f normalMatrix = matrices.last().normal();

		int cellU = phase % grid;
		int cellV = phase / grid;
		float u0 = (float) cellU / grid;
		float u1 = (float) (cellU + 1) / grid;
		float v0 = (float) cellV / grid;
		float v1 = (float) (cellV + 1) / grid;
		float edge = 0.01F / 256.0F;
		u1 -= edge;
		v1 -= edge;

		buffer.vertex(positionMatrix, -scale, -scale, 0.0F).color(red, green, blue, alpha)
				.uv(u1, v1).overlayCoords(overlay).uv2(light).normal(normalMatrix, 0.0F, 0.0F, 1.0F).endVertex();
		buffer.vertex(positionMatrix, -scale, scale, 0.0F).color(red, green, blue, alpha)
				.uv(u1, v0).overlayCoords(overlay).uv2(light).normal(normalMatrix, 0.0F, 0.0F, 1.0F).endVertex();
		buffer.vertex(positionMatrix, scale, scale, 0.0F).color(red, green, blue, alpha)
				.uv(u0, v0).overlayCoords(overlay).uv2(light).normal(normalMatrix, 0.0F, 0.0F, 1.0F).endVertex();
		buffer.vertex(positionMatrix, scale, -scale, 0.0F).color(red, green, blue, alpha)
				.uv(u0, v1).overlayCoords(overlay).uv2(light).normal(normalMatrix, 0.0F, 0.0F, 1.0F).endVertex();
	}
}
