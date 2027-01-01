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
 * The Raptor's blocky body: slim, with a long neck, a narrow head with a snapping jaw, grabby arms,
 * thin running legs and a long straight tail. Texture layout (64x64) must match tools/make_textures.py.
 */
public class RaptorModel extends EntityModel<PrehistoricRenderState> {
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

	public RaptorModel(ModelPart root) {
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
	}

	public static LayerDefinition createBodyLayer() {
		return LayerDefinition.create(createMesh(), 64, 64);
	}

	/** The king: the same body with a crown on its head. Its texture is 32 pixels taller, the crown is in the new part. */
	public static LayerDefinition createKingLayer() {
		MeshDefinition mesh = createMesh();
		mesh.getRoot().getChild("neck").getChild("head").addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(0, 64).addBox(-2.5F, -7.0F, -3.5F, 5.0F, 4.0F, 5.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 96);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block, y=24 is the ground, -z is the front.
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.0F, 6.0F, -7.0F, 6.0F, 7.0F, 13.0F), PartPose.ZERO);

		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(38, 0).addBox(-1.5F, -7.0F, -2.0F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 8.0F, -6.0F, 0.35F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 20).addBox(-2.0F, -3.0F, -7.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -6.5F, -0.5F, -0.35F, 0.0F, 0.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(24, 20).addBox(-1.5F, 0.0F, -6.0F, 3.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 1.0F, -0.5F));

		CubeListBuilder arm = CubeListBuilder.create().texOffs(50, 0).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F);
		root.addOrReplaceChild("right_arm", arm, PartPose.offsetAndRotation(-3.0F, 10.0F, -5.0F, -0.7F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_arm", arm, PartPose.offsetAndRotation(3.0F, 10.0F, -5.0F, -0.7F, 0.0F, 0.0F));

		addLeg(root, "right_leg", -2.5F, false);
		addLeg(root, "left_leg", 2.5F, true);

		PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(24, 32).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 5.5F, -0.08F, 0.0F, 0.0F));
		tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(0, 44).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 10.0F), PartPose.offset(0.0F, 0.5F, 7.5F));
		return mesh;
	}

	/** A running leg: thigh, then a thin shin with a foot. 11 + 5 + 8 = reaches the ground at y=24. */
	private static void addLeg(PartDefinition root, String name, float x, boolean mirror) {
		PartDefinition leg = root.addOrReplaceChild(name, CubeListBuilder.create().mirror(mirror)
				.texOffs(42, 20).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 6.0F, 4.0F), PartPose.offset(x, 11.0F, 1.0F));
		leg.addOrReplaceChild("shin", CubeListBuilder.create().mirror(mirror)
				.texOffs(0, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F)
				.texOffs(8, 32).addBox(-1.5F, 6.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(0.0F, 5.0F, 1.5F));
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.5F;
		this.neck.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4F;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;

		// Quick running steps.
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float swing = Mth.cos(pos * 0.8F) * 1.1F * speed;
		this.rightLeg.xRot = swing;
		this.leftLeg.xRot = -swing;
		this.rightShin.xRot = Math.max(0.0F, -swing) * 0.9F;
		this.leftShin.xRot = Math.max(0.0F, swing) * 0.9F;

		// The tail sways a little (raptors hold it straight for balance).
		float sway = Mth.sin(t * 0.1F + pos * 0.3F) * (0.05F + speed * 0.08F);
		this.tail.yRot = sway;
		this.tail2.yRot = sway * 1.5F;

		// Hunting: the claws reach forward and the jaw snaps.
		float reach = state.aggressive ? -1.3F : -0.7F;
		this.rightArm.xRot = reach + Mth.sin(t * 0.2F) * 0.1F;
		this.leftArm.xRot = reach + Mth.sin(t * 0.2F + Mth.PI) * 0.1F;
		this.jaw.xRot = state.aggressive ? 0.25F + Mth.abs(Mth.sin(t * 0.5F)) * 0.5F : 0.05F;
	}
}
