package com.jurassiccages.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Triceratops's blocky body: a wide body, four thick legs, a tail, and a big head with a beak,
 * a frill (the bony shield) and three horns. Babies have no long horns yet.
 * Texture layout (128x64) must match tools/make_textures.py.
 */
public class TriceratopsModel extends EntityModel<PrehistoricRenderState> {
	private final ModelPart head;
	private final ModelPart rightHorn;
	private final ModelPart leftHorn;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public TriceratopsModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.rightHorn = this.head.getChild("right_horn");
		this.leftHorn = this.head.getChild("left_horn");
		this.tail = root.getChild("tail");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		return LayerDefinition.create(createMesh(), 128, 64);
	}

	/** The king: the same body with a crown on its head. Its texture is 32 pixels taller, the crown is in the new part. */
	public static LayerDefinition createKingLayer() {
		MeshDefinition mesh = createMesh();
		mesh.getRoot().getChild("head").addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(0, 64).addBox(-4.0F, -8.0F, -5.5F, 8.0F, 4.0F, 4.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 96);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block (before the renderer makes it 1.5x bigger), y=24 is the ground, -z is the front.
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-7.0F, 4.0F, -10.0F, 14.0F, 12.0F, 20.0F), PartPose.ZERO);

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(68, 0).addBox(-5.0F, -4.0F, -9.0F, 10.0F, 9.0F, 9.0F)
				.texOffs(68, 18).addBox(-3.0F, -1.0F, -13.0F, 6.0F, 6.0F, 4.0F), PartPose.offset(0.0F, 10.0F, -9.0F));
		// The frill: a big flat shield behind the head, leaning back.
		head.addOrReplaceChild("frill", CubeListBuilder.create()
				.texOffs(0, 32).addBox(-9.0F, -13.0F, -1.0F, 18.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -1.0F, -0.2F, 0.0F, 0.0F));
		// Two long horns above the eyes, pointing forward, and a short one on the nose.
		CubeListBuilder horn = CubeListBuilder.create().texOffs(88, 18).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F);
		head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-3.0F, -3.5F, -6.0F, 1.1F, 0.0F, -0.1F));
		head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(3.0F, -3.5F, -6.0F, 1.1F, 0.0F, 0.1F));
		head.addOrReplaceChild("nose_horn", CubeListBuilder.create()
				.texOffs(96, 18).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -0.5F, -11.0F, 0.3F, 0.0F, 0.0F));

		root.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(40, 32).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 9.0F, -0.5F, 0.0F, 0.0F));

		CubeListBuilder leg = CubeListBuilder.create().texOffs(68, 32).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F);
		CubeListBuilder mirroredLeg = CubeListBuilder.create().mirror().texOffs(68, 32).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-4.5F, 16.0F, 6.5F));
		root.addOrReplaceChild("left_hind_leg", mirroredLeg, PartPose.offset(4.5F, 16.0F, 6.5F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-4.5F, 16.0F, -6.5F));
		root.addOrReplaceChild("left_front_leg", mirroredLeg, PartPose.offset(4.5F, 16.0F, -6.5F));
		return mesh;
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		// Charging: head down, horns pointing at you.
		if (state.aggressive) {
			this.head.xRot += 0.45F;
		}

		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightHindLeg.xRot = Mth.cos(pos * 0.55F) * 1.0F * speed;
		this.leftHindLeg.xRot = Mth.cos(pos * 0.55F + Mth.PI) * 1.0F * speed;
		this.rightFrontLeg.xRot = Mth.cos(pos * 0.55F + Mth.PI) * 1.0F * speed;
		this.leftFrontLeg.xRot = Mth.cos(pos * 0.55F) * 1.0F * speed;

		this.tail.yRot = Mth.sin(state.ageInTicks * 0.08F) * 0.15F;

		this.rightHorn.visible = !state.isBaby;
		this.leftHorn.visible = !state.isBaby;
	}
}
