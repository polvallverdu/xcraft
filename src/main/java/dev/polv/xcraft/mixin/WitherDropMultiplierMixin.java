package dev.polv.xcraft.mixin;

import dev.polv.xcraft.MultiplierUtil;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Wither's nether star is not in its loot table: WitherBoss.dropCustomDeathLoot spawns it directly, so
 * EntityDropMultiplierMixin never sees it. Mark that call so DropSpawnMixin multiplies the star when it drops.
 */
@Mixin(WitherBoss.class)
public abstract class WitherDropMultiplierMixin {

	// By name only: its parameters changed over the versions, and WitherBoss declares it once
	@Inject(method = "dropCustomDeathLoot", at = @At("HEAD"))
	private void xcraft$markNetherStar(CallbackInfo ci) {
		MultiplierUtil.WITHER_STAR.set(true);
	}

	@Inject(method = "dropCustomDeathLoot", at = @At("TAIL"))
	private void xcraft$clearNetherStar(CallbackInfo ci) {
		MultiplierUtil.WITHER_STAR.set(false);
	}
}
