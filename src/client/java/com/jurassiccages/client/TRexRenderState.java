package com.jurassiccages.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the T-Rex renderer needs to know each frame, on top of the normal mob things. */
public class TRexRenderState extends LivingEntityRenderState {
	/** True while it is chasing someone: the jaw snaps. */
	public boolean aggressive;
}
