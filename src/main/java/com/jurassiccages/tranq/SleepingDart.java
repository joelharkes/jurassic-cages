package com.jurassiccages.tranq;

import com.jurassiccages.Balance;
import com.jurassiccages.JurassicCages;
import com.jurassiccages.ModContent;
import com.jurassiccages.king.DinoKing;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A flying sleeping dart. It doesn't hurt: any mob it hits falls asleep (except the bosses). */
public class SleepingDart extends ThrowableItemProjectile {
	/** Mobs that a dart can't put to sleep (the Ender Dragon and the Wither). */
	public static final TagKey<EntityType<?>> CANNOT_BE_PUT_TO_SLEEP =
			TagKey.create(Registries.ENTITY_TYPE, JurassicCages.id("cannot_be_put_to_sleep"));

	public SleepingDart(EntityType<? extends SleepingDart> type, Level level) {
		super(type, level);
	}

	public SleepingDart(ServerLevel level, LivingEntity owner, ItemStack stack) {
		super(ModContent.SLEEPING_DART_ENTITY, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModContent.SLEEPING_DART;
	}

	// Flies almost straight, a little bit of drop.
	@Override
	protected double getDefaultGravity() {
		return Balance.DART_GRAVITY;
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (DinoKing.isTooStrong(result.getEntity())) {
			if (this.getOwner() instanceof ServerPlayer player) {
				player.sendOverlayMessage(Component.translatable("entity.jurassic_cages.king.too_strong"));
			}
			return;
		}
		if (result.getEntity() instanceof Mob mob && !mob.is(CANNOT_BE_PUT_TO_SLEEP)
				&& this.level() instanceof ServerLevel level) {
			mob.addEffect(new MobEffectInstance(ModContent.ASLEEP, Balance.DART_SLEEP_TICKS), this.getOwner());
			mob.setTarget(null);
			mob.getNavigation().stop();
			level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getEyeY(), mob.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
			mob.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.6F);
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide()) {
			this.discard(); // the dart is used up
		}
	}
}
