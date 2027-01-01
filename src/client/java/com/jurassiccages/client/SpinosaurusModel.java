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
 * The Spinosaurus's blocky body: like the T-Rex, but with a tall sail on its back, a long crocodile-like snout,
 * longer arms with claws and a tall, flat swimming tail. Texture layout (128x128) must match tools/make_textures.py.
 */
public class SpinosaurusModel extends EntityModel<PrehistoricRenderState> {
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart rightShin;
	private final ModelPart leftLeg;
	private final ModelPart leftShin;
	private final ModelPart tail;
	private final ModelPart tail2;
	private final ModelPart tail3;

	public SpinosaurusModel(ModelPart root) {
		super(root);
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.rightShin = this.rightLeg.getChild("shin");
		this.leftLeg = root.getChild("left_leg");
		this.leftShin = this.leftLeg.getChild("shin");
		this.tail = root.getChild("tail");
		this.tail2 = this.tail.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
	}

	public static LayerDefinition createBodyLayer() {
		return LayerDefinition.create(createMesh(), 128, 128);
	}

	/** The king: the same body with a crown on its head. Its texture is 32 pixels taller, the crown is in the new part. */
	public static LayerDefinition createKingLayer() {
		MeshDefinition mesh = createMesh();
		mesh.getRoot().getChild("neck").getChild("head").addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(0, 128).addBox(-3.0F, -9.0F, -4.5F, 6.0F, 4.0F, 5.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 160);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block (before the renderer makes it bigger), y=24 is the ground, -z is the front.
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, 0.0F, -11.0F, 10.0F, 11.0F, 20.0F)
				// The sail: a tall thin wall along the back.
				// (24 + 4 units tall: with the renderer's 2.6x that is about 4.5 blocks.)
				.texOffs(0, 80).addBox(-0.5F, -24.0F, -9.0F, 1.0F, 24.0F, 16.0F)
				// The rounded top of the sail.
				.texOffs(0, 64).addBox(-0.5F, -28.0F, -6.0F, 1.0F, 4.0F, 10.0F), PartPose.ZERO);

		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(94, 0).addBox(-3.0F, -6.0F, -5.0F, 6.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -10.0F, 0.45F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(94, 15).addBox(-3.5F, -5.0F, -5.0F, 7.0F, 6.0F, 6.0F)
				.texOffs(0, 31).addBox(-2.5F, -3.0F, -17.0F, 5.0F, 4.0F, 12.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -2.5F, -0.45F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(34, 31).addBox(-2.0F, 0.0F, -12.0F, 4.0F, 2.0F, 12.0F), PartPose.offset(0.0F, 1.0F, -5.0F));

		CubeListBuilder arm = CubeListBuilder.create().texOffs(66, 31).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 7.0F, 3.0F);
		root.addOrReplaceChild("right_arm", arm, PartPose.offsetAndRotation(-5.5F, 6.0F, -8.0F, -0.6F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_arm", arm, PartPose.offsetAndRotation(5.5F, 6.0F, -8.0F, -0.6F, 0.0F, 0.0F));

		addLeg(root, "right_leg", -5.0F, false);
		addLeg(root, "left_leg", 5.0F, true);

		// A tall, flat tail: good for swimming.
		PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 47).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 7.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 8.0F, -0.1F, 0.0F, 0.0F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(34, 47).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 7.0F, 10.0F), PartPose.offset(0.0F, 0.5F, 9.5F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(62, 47).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 6.0F, 8.0F), PartPose.offset(0.0F, 0.5F, 9.5F));
		return mesh;
	}

	/** A strong leg: thigh, then a shin with a big foot. 8 + 8 + 8 = reaches the ground at y=24. */
	private static void addLeg(PartDefinition root, String name, float x, boolean mirror) {
		PartDefinition leg = root.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror)
				.texOffs(76, 31).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 6.0F), PartPose.offset(x, 8.0F, 2.0F));
		leg.addOrReplaceChild("shin", CubeListBuilder.create().mirror(mirror)
				.texOffs(98, 31).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
				.texOffs(98, 41).addBox(-2.5F, 6.0F, -5.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 8.0F, 1.5F));
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.5F;
		this.neck.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4F;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;

		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float swing = Mth.cos(pos * 0.45F) * 0.9F * speed;
		this.rightLeg.xRot = swing;
		this.leftLeg.xRot = -swing;
		this.rightShin.xRot = Math.max(0.0F, -swing) * 0.8F;
		this.leftShin.xRot = Math.max(0.0F, swing) * 0.8F;

		// The tail swishes a lot: it's a swimming tail.
		float swish = Mth.sin(t * 0.08F + pos * 0.25F) * (0.1F + speed * 0.2F);
		this.tail.yRot = swish;
		this.tail2.yRot = swish * 1.4F;
		this.tail3.yRot = swish * 1.8F;

		// Hunting: the claws reach forward and the long jaws snap.
		float reach = state.aggressive ? -1.2F : -0.6F;
		this.rightArm.xRot = reach + Mth.sin(t * 0.12F) * 0.1F;
		this.leftArm.xRot = reach + Mth.sin(t * 0.12F + Mth.PI) * 0.1F;
		this.jaw.xRot = state.aggressive ? 0.3F + Mth.abs(Mth.sin(t * 0.3F)) * 0.5F : 0.06F + Mth.sin(t * 0.05F) * 0.04F;
	}
}
