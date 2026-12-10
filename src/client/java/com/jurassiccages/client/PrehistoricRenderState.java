package com.jurassiccages.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the prehistoric animal renderers need to know each frame, on top of the normal mob things. */
public class PrehistoricRenderState extends LivingEntityRenderState {
	/** True while it is attacking someone (T-Rex: the jaw snaps; Triceratops and mammoth: the head goes down to charge). */
	public boolean aggressive;
}
