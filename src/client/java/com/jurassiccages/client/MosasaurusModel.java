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
 * The Mosasaurus's blocky body: a long body, a big head with a jaw full of teeth, four flippers and a tail
 * in two pieces with a shark-like fin. Everything hangs on the body, so the whole animal tilts when it
 * swims up or down. Texture layout (128x64) must match tools/make_textures.py.
 */
public class MosasaurusModel extends EntityModel<PrehistoricRenderState> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart tail;
	private final ModelPart tail2;
	private final ModelPart rightFrontFlipper;
	private final ModelPart leftFrontFlipper;
	private final ModelPart rightBackFlipper;
	private final ModelPart leftBackFlipper;

	public MosasaurusModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.tail = this.body.getChild("tail");
		this.tail2 = this.tail.getChild("tail2");
		this.rightFrontFlipper = this.body.getChild("right_front_flipper");
		this.leftFrontFlipper = this.body.getChild("left_front_flipper");
		this.rightBackFlipper = this.body.getChild("right_back_flipper");
		this.leftBackFlipper = this.body.getChild("left_back_flipper");
	}

	public static LayerDefinition createBodyLayer() {
		return LayerDefinition.create(createMesh(), 128, 64);
	}

	/** The king: the same body with a crown on its head. Its texture is 32 pixels taller, the crown is in the new part. */
	public static LayerDefinition createKingLayer() {
		MeshDefinition mesh = createMesh();
		mesh.getRoot().getChild("body").getChild("head").addOrReplaceChild("crown", CubeListBuilder.create()
				.texOffs(0, 64).addBox(-3.0F, -8.0F, -8.0F, 6.0F, 4.0F, 6.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 96);
	}

	private static MeshDefinition createMesh() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Model space: 16 units = 1 block (before the renderer makes it 2x bigger), y=24 is the bottom, -z is the front.
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -4.5F, -10.0F, 10.0F, 9.0F, 20.0F), PartPose.offset(0.0F, 18.5F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(60, 0).addBox(-4.0F, -4.0F, -10.0F, 8.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 0.0F, -10.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(60, 16).addBox(-3.5F, 0.0F, -9.0F, 7.0F, 3.0F, 9.0F), PartPose.offset(0.0F, 2.0F, -0.5F));

		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 29).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 9.5F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(38, 29).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 11.5F));
		// The tail fin points down, like a shark's turned over.
		tail2.addOrReplaceChild("fin", CubeListBuilder.create()
				.texOffs(66, 29).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 8.5F, 0.3F, 0.0F, 0.0F));

		CubeListBuilder frontRight = CubeListBuilder.create().texOffs(78, 29).addBox(-7.0F, -0.5F, -2.0F, 7.0F, 1.0F, 5.0F);
		CubeListBuilder frontLeft = CubeListBuilder.create().mirror().texOffs(78, 29).addBox(0.0F, -0.5F, -2.0F, 7.0F, 1.0F, 5.0F);
		CubeListBuilder backRight = CubeListBuilder.create().texOffs(78, 35).addBox(-5.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F);
		CubeListBuilder backLeft = CubeListBuilder.create().mirror().texOffs(78, 35).addBox(0.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F);
		body.addOrReplaceChild("right_front_flipper", frontRight, PartPose.offset(-5.0F, 3.0F, -6.0F));
		body.addOrReplaceChild("left_front_flipper", frontLeft, PartPose.offset(5.0F, 3.0F, -6.0F));
		body.addOrReplaceChild("right_back_flipper", backRight, PartPose.offset(-5.0F, 3.0F, 6.0F));
		body.addOrReplaceChild("left_back_flipper", backLeft, PartPose.offset(5.0F, 3.0F, 6.0F));
		return mesh;
	}

	@Override
	public void setupAnim(PrehistoricRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		// Tilts up or down when it swims up or down.
		this.body.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;

		// The tail swishes side to side, faster when it swims fast.
		float speed = Math.min(1.0F, state.walkAnimationSpeed * 2.0F);
		float swish = Mth.sin(t * (0.12F + speed * 0.2F)) * (0.15F + speed * 0.2F);
		this.tail.yRot = swish;
		this.tail2.yRot = swish * 1.6F;

		// The flippers paddle.
		float paddle = Mth.sin(t * 0.15F) * 0.3F;
		this.rightFrontFlipper.zRot = -0.2F + paddle;
		this.leftFrontFlipper.zRot = 0.2F - paddle;
		this.rightBackFlipper.zRot = -0.2F - paddle;
		this.leftBackFlipper.zRot = 0.2F + paddle;

		// Hunting: the jaws snap wide open and shut.
		this.jaw.xRot = state.aggressive ? 0.3F + Mth.abs(Mth.sin(t * 0.3F)) * 0.6F : 0.05F + Mth.sin(t * 0.05F) * 0.04F;
	}
}
