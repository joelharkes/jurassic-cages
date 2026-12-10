package com.jurassiccages.tranq;

import com.jurassiccages.Balance;
import com.jurassiccages.ModContent;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Right-click: shoots a Sleeping Dart (needs darts in your inventory, except in Creative).
 * A short wait between shots.
 */
public class TranquilizerGunItem extends Item {
	public TranquilizerGunItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack gun = player.getItemInHand(hand);
		ItemStack darts = findDarts(player);
		if (darts.isEmpty() && !player.isCreative()) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6F, 1.6F);
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("item.jurassic_cages.tranquilizer_gun.no_darts"));
			}
			return InteractionResult.FAIL;
		}

		if (level instanceof ServerLevel serverLevel) {
			ItemStack shot = darts.isEmpty() ? new ItemStack(ModContent.SLEEPING_DART) : darts.copyWithCount(1);
			Projectile.spawnProjectileFromRotation(SleepingDart::new, serverLevel, shot, player, 0.0F, Balance.DART_SPEED, Balance.DART_INACCURACY);
			if (!player.isCreative()) {
				darts.shrink(1);
			}
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8F, 1.8F);
		player.getCooldowns().addCooldown(gun, Balance.GUN_COOLDOWN_TICKS);
		return InteractionResult.SUCCESS;
	}

	/** Darts in the other hand first, then anywhere in the inventory. */
	private static ItemStack findDarts(Player player) {
		ItemStack offhand = player.getOffhandItem();
		if (offhand.is(ModContent.SLEEPING_DART)) {
			return offhand;
		}
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(ModContent.SLEEPING_DART)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}
}
