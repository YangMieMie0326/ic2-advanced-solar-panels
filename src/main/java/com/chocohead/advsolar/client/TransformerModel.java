package com.chocohead.advsolar.client;

import com.chocohead.advsolar.AdvancedSolarPanels;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Shared model geometry for the Molecular Transformer, used by both the world BlockEntityRenderer
 * and the item-level {@link net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer}.
 *
 * <p>Geometry is ported 1:1 from the 1.12.2 {@code PrettyMolecularTransformerModel}: a base, a
 * translucent work zone, a top plate, an electrical cap and three wings spaced 120&deg; apart
 * around the Y axis. The wings are real ModelPart children with a Y rotation, which a plain block
 * JSON model cannot express (element rotation is capped at &plusmn;45&deg;).</p>
 *
 * <p>The original model renders the opaque body first, then the translucent {@code coreWorkZone}
 * through a separate alpha-blend pass. The opaque and glass parts are therefore baked separately so
 * the renderers can feed them to different {@link net.minecraft.client.renderer.RenderType}s.</p>
 */
final class TransformerModel {
	static final ResourceLocation MODEL_TEXTURE =
			ResourceLocation.fromNamespaceAndPath(AdvancedSolarPanels.MODID, "textures/models/texturemoleculartransformer.png");

	/** Opaque machine body plus the three wings; rendered with a cutout render type. */
	final ModelPart opaque;
	/** Translucent glass work zone; rendered with an alpha-blended translucent render type. */
	final ModelPart workZone;

	private TransformerModel(ModelPart opaque, ModelPart workZone) {
		this.opaque = opaque;
		this.workZone = workZone;
	}

	static TransformerModel create() {
		MeshDefinition opaqueData = new MeshDefinition();
		PartDefinition opaqueRoot = opaqueData.getRoot();

		// coreBottom: offset(-5, 4, -5), size(10, 3, 10), UV (0, 0)
		opaqueRoot.addOrReplaceChild("coreBottom",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5, 4, -5, 10, 3, 10),
				PartPose.offset(0, 0, 0));

		// coreTopElectr: offset(-2, -8, -1.466667), size(3, 2, 3), UV (25, 44)
		opaqueRoot.addOrReplaceChild("coreTopElectr",
				CubeListBuilder.create().texOffs(25, 44).addBox(-2, -8, -1.466667F, 3, 2, 3),
				PartPose.offset(0, 0, 0));

		// coreTopPlate: offset(-5, -7, -4.5), size(9, 3, 9), UV (0, 30)
		opaqueRoot.addOrReplaceChild("coreTopPlate",
				CubeListBuilder.create().texOffs(0, 30).addBox(-5, -7, -4.5F, 9, 3, 9),
				PartPose.offset(0, 0, 0));

		// Three wings at 0, -120, +120 degrees around Y. Each wing has an upper slab
		// (ElTop, UV 20,16) and a lower ear (ElBottom, UV 49,16).
		addWing(opaqueRoot, "wing1", 0.0F);
		addWing(opaqueRoot, "wing2", -2.094395F);
		addWing(opaqueRoot, "wing3", 2.094395F);

		MeshDefinition glassData = new MeshDefinition();
		PartDefinition glassRoot = glassData.getRoot();
		// coreWorkZone: offset(-3, -4, -3), size(6, 9, 6), UV (0, 44) — translucent glass core
		glassRoot.addOrReplaceChild("coreWorkZone",
				CubeListBuilder.create().texOffs(0, 44).addBox(-3, -4, -3, 6, 9, 6),
				PartPose.offset(0, 0, 0));

		return new TransformerModel(
				LayerDefinition.create(opaqueData, 128, 64).bakeRoot(),
				LayerDefinition.create(glassData, 128, 64).bakeRoot());
	}

	private static void addWing(PartDefinition root, String name, float yaw) {
		PartDefinition wing = root.addOrReplaceChild(name,
				CubeListBuilder.create().texOffs(20, 16).addBox(3, -8, -5, 4, 3, 10),
				PartPose.offsetAndRotation(0, 0, 0, 0.0F, yaw, 0.0F));
		wing.addOrReplaceChild("bottom",
				CubeListBuilder.create().texOffs(49, 16).addBox(4, 3, -3, 3, 5, 6),
				PartPose.offset(0, 0, 0));
	}
}
