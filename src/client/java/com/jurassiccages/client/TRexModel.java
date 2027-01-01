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
 * The T-Rex's blocky body: a big body, a neck, a huge head with a jaw that opens, tiny arms,
 * two strong legs (thigh, shin and foot) and a long tail in three pieces so it can swish.
 * Texture layout (128x64) must match tools/make_textures.py.
 */
public class TRexModel extends EntityModel<PrehistoricRenderState> {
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

	public TRexModel(ModelPart root) {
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
		return LayerDefinition.create(createMesh(), 128, 64);
	}

	/** The king: the same body with a crown on its head. Its texture is 32 pixels taller, the crown is in the new part. */
	public static LayerDefinition createKingLayer() {
		MeshDefinition mesh = createMesh();
		mesh.getRoot().getChild("neck").getChild("head").addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(0, 64).addBox(-4.0F, -11.0F, -5.5F, 8.0F, 4.0F, 6.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 96);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block (before the renderer makes it bigger), y=24 is the ground, -z is the front.
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, 0.0F, -11.0F, 12.0F, 12.0F, 20.0F), PartPose.ZERO);

		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(64, 0).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -9.0F, 0.35F, 0.0F, 0.0F));
		// The head sits on top of the neck. It is turned back upright so it looks straight ahead.
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(92, 0).addBox(-5.0F, -7.0F, -6.0F, 10.0F, 8.0F, 7.0F)
				.texOffs(64, 20).addBox(-4.0F, -5.0F, -15.0F, 8.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -5.0F, -3.0F, -0.35F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(0, 32).addBox(-3.5F, 0.0F, -10.0F, 7.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, -5.0F));

		CubeListBuilder arm = CubeListBuilder.create().texOffs(98, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
		root.addOrReplaceChild("right_arm", arm, PartPose.offsetAndRotation(-6.5F, 7.0F, -8.0F, -0.9F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_arm", arm, PartPose.offsetAndRotation(6.5F, 7.0F, -8.0F, -0.9F, 0.0F, 0.0F));

		addLeg(root, "right_leg", -6.0F, false);
		addLeg(root, "left_leg", 6.0F, true);

		PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 48).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 7.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 8.0F, -0.12F, 0.0F, 0.0F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(32, 48).addBox(-2.5F, 0.0F, 0.0F, 5.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 1.0F, 7.5F));
		tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(58, 48).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 1.0F, 7.5F));
		return mesh;
	}

	/** A strong leg: thigh, then a shin with a big three-toed foot. 8 + 8 + 8 = reaches the ground at y=24. */
	private static void addLeg(PartDefinition root, String name, float x, boolean mirror) {
		CubeListBuilder thigh = CubeListBuilder.create().mirror(mirror).texOffs(34, 32).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 6.0F);
		PartDefinition leg = root.addOrReplaceChild(name, thigh, PartPose.offset(x, 8.0F, 2.0F));
		leg.addOrReplaceChild("shin", CubeListBuilder.create().mirror(mirror)
				.texOffs(56, 35).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
				.texOffs(72, 35).addBox(-2.5F, 6.0F, -5.0F, 5.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 8.0F, 1.5F));
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.5F;
		this.neck.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4F;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;

		// Big, heavy steps: the thigh swings and the shin bends the other way.
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float swing = Mth.cos(pos * 0.45F) * 0.9F * speed;
		this.rightLeg.xRot = swing;
		this.leftLeg.xRot = -swing;
		this.rightShin.xRot = Math.max(0.0F, -swing) * 0.8F;
		this.leftShin.xRot = Math.max(0.0F, swing) * 0.8F;

		// The tail swishes from side to side, more while walking.
		float swish = Mth.sin(t * 0.07F + pos * 0.2F) * (0.08F + speed * 0.15F);
		this.tail.yRot = swish;
		this.tail2.yRot = swish * 1.3F;
		this.tail3.yRot = swish * 1.6F;

		// The tiny arms wiggle.
		this.rightArm.xRot = -0.9F + Mth.sin(t * 0.15F) * 0.15F;
		this.leftArm.xRot = -0.9F + Mth.sin(t * 0.15F + Mth.PI) * 0.15F;

		// The jaw hangs a bit open. When it is chasing someone, it snaps open and shut.
		this.jaw.xRot = state.aggressive ? 0.35F + Mth.abs(Mth.sin(t * 0.35F)) * 0.45F : 0.08F + Mth.sin(t * 0.05F) * 0.05F;
	}
}
