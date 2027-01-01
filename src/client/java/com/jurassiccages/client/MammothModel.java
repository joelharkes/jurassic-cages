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
 * The mammoth's blocky body: a big hairy body with a hump, four thick legs, a head with ears,
 * a trunk (two pieces, so it can swing) and two curved tusks. Babies have no tusks.
 * Texture layout (128x64) must match tools/make_textures.py.
 */
public class MammothModel extends EntityModel<PrehistoricRenderState> {
	private final ModelPart head;
	private final ModelPart trunk;
	private final ModelPart trunkTip;
	private final ModelPart rightTusk;
	private final ModelPart leftTusk;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public MammothModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.trunk = this.head.getChild("trunk");
		this.trunkTip = this.trunk.getChild("trunk_tip");
		this.rightTusk = this.head.getChild("right_tusk");
		this.leftTusk = this.head.getChild("left_tusk");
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
				.texOffs(0, 64).addBox(-4.0F, -10.0F, -6.5F, 8.0F, 4.0F, 6.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 96);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block (before the renderer makes it 1.5x bigger), y=24 is the ground.
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-7.0F, 4.0F, -10.0F, 14.0F, 14.0F, 20.0F)
				.texOffs(68, 0).addBox(-5.0F, 0.0F, -9.0F, 10.0F, 4.0F, 10.0F), PartPose.ZERO);

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(68, 14).addBox(-5.0F, -6.0F, -7.0F, 10.0F, 10.0F, 7.0F)
				.texOffs(46, 34).addBox(-6.0F, -4.0F, -4.0F, 1.0F, 5.0F, 4.0F)
				.texOffs(46, 34).mirror().addBox(5.0F, -4.0F, -4.0F, 1.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 8.0F, -10.0F));
		PartDefinition trunk = head.addOrReplaceChild("trunk", CubeListBuilder.create()
				.texOffs(20, 34).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 3.0F), PartPose.offset(0.0F, 2.0F, -6.5F));
		trunk.addOrReplaceChild("trunk_tip", CubeListBuilder.create()
				.texOffs(34, 34).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 5.0F, 3.0F), PartPose.offset(0.0F, 7.5F, -0.25F));
		addTusk(head, "right_tusk", -3.5F);
		addTusk(head, "left_tusk", 3.5F);

		root.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(56, 34).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 10.0F, 0.3F, 0.0F, 0.0F));

		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 34).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F);
		CubeListBuilder mirroredLeg = CubeListBuilder.create().mirror().texOffs(0, 34).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-4.0F, 16.0F, 7.0F));
		root.addOrReplaceChild("left_hind_leg", mirroredLeg, PartPose.offset(4.0F, 16.0F, 7.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-4.0F, 16.0F, -6.5F));
		root.addOrReplaceChild("left_front_leg", mirroredLeg, PartPose.offset(4.0F, 16.0F, -6.5F));
		return mesh;
	}

	/** A tusk: comes out of the face, points forward, and its tip curls up. */
	private static void addTusk(PartDefinition head, String name, float x) {
		PartDefinition tusk = head.addOrReplaceChild(name, CubeListBuilder.create()
				.texOffs(64, 34).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(x, 3.0F, -6.0F, 0.35F, 0.0F, 0.0F));
		tusk.addOrReplaceChild("tip", CubeListBuilder.create()
				.texOffs(84, 34).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -7.5F, -1.0F, 0.0F, 0.0F));
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;

		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		// Heavy, slow steps.
		this.rightHindLeg.xRot = Mth.cos(pos * 0.5F) * 1.0F * speed;
		this.leftHindLeg.xRot = Mth.cos(pos * 0.5F + Mth.PI) * 1.0F * speed;
		this.rightFrontLeg.xRot = Mth.cos(pos * 0.5F + Mth.PI) * 1.0F * speed;
		this.leftFrontLeg.xRot = Mth.cos(pos * 0.5F) * 1.0F * speed;

		// The trunk gently swings, a bit more while walking. The tail wags.
		float t = state.ageInTicks;
		this.trunk.xRot = Mth.sin(t * 0.08F) * 0.12F - speed * 0.3F;
		this.trunk.zRot = Mth.sin(t * 0.05F) * 0.08F;
		this.trunkTip.xRot = -0.35F + Mth.sin(t * 0.08F + 1.0F) * 0.15F;
		// Charging: head down (tusks forward), trunk curled up out of the way.
		if (state.aggressive && !state.isBaby) {
			this.head.xRot += 0.35F;
			this.trunk.xRot = -0.9F;
			this.trunkTip.xRot = -0.9F;
		}
		this.tail.zRot = Mth.sin(t * 0.1F) * 0.2F;

		this.rightTusk.visible = !state.isBaby;
		this.leftTusk.visible = !state.isBaby;
	}
}
