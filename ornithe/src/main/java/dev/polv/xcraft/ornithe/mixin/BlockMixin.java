package dev.polv.xcraft.ornithe.mixin;

import dev.polv.xcraft.ornithe.Config;
import dev.polv.xcraft.ornithe.Drops;
import dev.polv.xcraft.ornithe.OrnitheXcraft;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ore drops and per-block multipliers. A player harvest runs either the Silk Touch branch (drops the block itself)
 * or the normal drop call; only the normal call is marked, and every stack spawned while it runs is multiplied.
 */
@Mixin(Block.class)
public abstract class BlockMixin {

	//? if >=1.13 {
	/*@Inject(method = "afterMinedByPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockState;dropItems(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V"))
	*///?} else {
	@Inject(method = "afterMinedByPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropItems(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;I)V"))
	//?}
	private void xcraft$beforeNormalDrops(CallbackInfo ci) {
		Block self = (Block) (Object) this;
		if (Drops.blockMultiplier(self) != 1) Drops.HARVESTED_BLOCK.set(self);
	}

	//? if >=1.13 {
	/*@Inject(method = "afterMinedByPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/BlockState;dropItems(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V", shift = At.Shift.AFTER))
	*///?} else {
	@Inject(method = "afterMinedByPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropItems(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;I)V", shift = At.Shift.AFTER))
	//?}
	private void xcraft$afterNormalDrops(CallbackInfo ci) {
		Drops.HARVESTED_BLOCK.remove();
	}

	@Inject(method = "dropItem(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"), cancellable = true)
	private static void xcraft$multiplyOreDrop(World world, BlockPos pos, ItemStack stack, CallbackInfo ci) {
		Block block = Drops.HARVESTED_BLOCK.get();
		// An ore block itself (e.g. iron ore) is never multiplied
		if (block == null || Drops.isEmpty(stack) || (Drops.isOre(block) && Drops.isBlockItself(block, stack))) return;
		double multiplier = Drops.blockMultiplier(block);
		long total = Config.scale(Drops.count(stack), multiplier);
		Drops.HARVESTED_BLOCK.remove();
		try {
			// Replaces the vanilla drop (cancelled below): fewer items, or none, below x1
			for (ItemStack part : Drops.split(stack, total)) Block.dropItem(world, pos, part);
			OrnitheXcraft.debug("block x" + Config.format(multiplier) + ": " + Drops.count(stack) + " -> " + total);
		} finally {
			Drops.HARVESTED_BLOCK.set(block);
		}
		ci.cancel();
	}
}
