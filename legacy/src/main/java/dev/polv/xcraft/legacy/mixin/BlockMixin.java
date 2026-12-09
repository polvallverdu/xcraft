package dev.polv.xcraft.legacy.mixin;

import dev.polv.xcraft.legacy.Config;
import dev.polv.xcraft.legacy.Drops;
import dev.polv.xcraft.legacy.LegacyXcraft;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.8 {
import net.minecraft.util.math.BlockPos;
//?} else {
/*import org.spongepowered.asm.mixin.Shadow;
*///?}

import java.util.List;

/**
 * Ore drops and per-block multipliers. A player harvest runs either the Silk Touch branch (drops the block itself)
 * or the normal drop call; only the normal call is marked, and every stack spawned while it runs is replaced by the
 * multiplied stacks (fewer, or none, below x1).
 */
@Mixin(Block.class)
public abstract class BlockMixin {

	//? if >=1.13 {
	/*@Inject(method = "method_8651", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;method_16867(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V"))
	*///?} else if >=1.9 {
	@Inject(method = "method_8651", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropAsItem(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"))
	//?} else if >=1.8 {
	/*@Inject(method = "harvest", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropAsItem(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"))
	*///?} else {
	/*@Inject(method = "method_424", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;canStayPlaced(Lnet/minecraft/world/World;IIIII)V"))
	*///?}
	private void xcraft$beforeNormalDrops(CallbackInfo ci) {
		Block self = (Block) (Object) this;
		if (Drops.blockMultiplier(self) != 1) Drops.HARVESTED_BLOCK.set(self);
	}

	//? if >=1.13 {
	/*@Inject(method = "method_8651", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;method_16867(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V", shift = At.Shift.AFTER))
	*///?} else if >=1.9 {
	@Inject(method = "method_8651", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropAsItem(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V", shift = At.Shift.AFTER))
	//?} else if >=1.8 {
	/*@Inject(method = "harvest", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropAsItem(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V", shift = At.Shift.AFTER))
	*///?} else {
	/*@Inject(method = "method_424", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;canStayPlaced(Lnet/minecraft/world/World;IIIII)V", shift = At.Shift.AFTER))
	*///?}
	private void xcraft$afterNormalDrops(CallbackInfo ci) {
		Drops.HARVESTED_BLOCK.remove();
	}

	//? if >=1.8 {
	@Inject(method = "onBlockBreak", at = @At("HEAD"), cancellable = true)
	private static void xcraft$multiplyOreDrop(World world, BlockPos pos, ItemStack stack, CallbackInfo ci) {
		Block block = Drops.HARVESTED_BLOCK.get();
		// An ore block itself (e.g. iron ore) is never multiplied
		if (block == null || Drops.isEmpty(stack) || (Drops.isOre(block) && Drops.isBlockItself(block, stack))) {
			Drops.capture(stack);
			return;
		}
		double multiplier = Drops.blockMultiplier(block);
		Drops.HARVESTED_BLOCK.remove();
		try {
			List<ItemStack> parts = Drops.multiply(stack, multiplier);
			for (ItemStack part : parts) Block.onBlockBreak(world, pos, part);
			LegacyXcraft.debug("block x" + Config.format(multiplier) + ": " + Drops.count(stack) + " -> " + Drops.total(parts));
		} finally {
			Drops.HARVESTED_BLOCK.set(block);
		}
		ci.cancel();
	}
	//?} else {
	/*@Shadow
	protected abstract void method_422(World world, int x, int y, int z, ItemStack stack);

	@Inject(method = "method_422", at = @At("HEAD"), cancellable = true)
	private void xcraft$multiplyOreDrop(World world, int x, int y, int z, ItemStack stack, CallbackInfo ci) {
		Block block = Drops.HARVESTED_BLOCK.get();
		// An ore block itself is never multiplied
		if (block == null || Drops.isEmpty(stack) || (Drops.isOre(block) && Drops.isBlockItself(block, stack))) {
			Drops.capture(stack);
			return;
		}
		double multiplier = Drops.blockMultiplier(block);
		Drops.HARVESTED_BLOCK.remove();
		try {
			List<ItemStack> parts = Drops.multiply(stack, multiplier);
			for (ItemStack part : parts) method_422(world, x, y, z, part);
			LegacyXcraft.debug("block x" + Config.format(multiplier) + ": " + Drops.count(stack) + " -> " + Drops.total(parts));
		} finally {
			Drops.HARVESTED_BLOCK.set(block);
		}
		ci.cancel();
	}
	*///?}
}
