package dev.polv.xcraft.ornithe.mixin;

import dev.polv.xcraft.ornithe.Config;
import dev.polv.xcraft.ornithe.Drops;
import dev.polv.xcraft.ornithe.OrnitheXcraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Every entity item drop goes through dropItem(ItemStack, float); multiply it while mob loot is marked. The
 * vanilla drop is cancelled and replaced by the multiplied total, so multipliers below 1 reduce it (x0 drops
 * nothing, returning null like vanilla does for an empty stack).
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

	@Shadow
	public abstract ItemEntity dropItem(ItemStack stack, float yOffset);

	@Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/ItemEntity;", at = @At("HEAD"), cancellable = true)
	private void xcraft$multiplyMobLoot(ItemStack stack, float yOffset, CallbackInfoReturnable<ItemEntity> cir) {
		if (!Drops.MOB_LOOT.get() || Drops.isEmpty(stack)) {
			xcraft$multiplyLateDrop(stack, yOffset, cir);
			return;
		}
		double multiplier = Drops.mobMultiplier((Entity) (Object) this);
		long total = Config.scale(Drops.count(stack), multiplier);
		Drops.MOB_LOOT.set(false);
		ItemEntity last = null;
		try {
			for (ItemStack part : Drops.split(stack, total)) last = dropItem(part, yOffset);
			OrnitheXcraft.debug("mob loot x" + Config.format(multiplier) + ": " + Drops.count(stack) + " -> " + total);
		} finally {
			Drops.MOB_LOOT.set(true);
		}
		cir.setReturnValue(last);
	}

	/** Drops outside the loot window: a mob's head or music disc right after its death, a falling dragon egg. */
	@Unique
	private void xcraft$multiplyLateDrop(ItemStack stack, float yOffset, CallbackInfoReturnable<ItemEntity> cir) {
		if (Drops.LATE_EXTRA.get() || Drops.isEmpty(stack)) return;
		double multiplier = Drops.lateDropMultiplier((Entity) (Object) this, stack);
		if (multiplier == 1) return;
		long total = Config.scale(Drops.count(stack), multiplier);
		Drops.LATE_EXTRA.set(true);
		ItemEntity last = null;
		try {
			// Replaces the vanilla drop (cancelled below): fewer items, or none, below x1
			for (ItemStack part : Drops.split(stack, total)) last = dropItem(part, yOffset);
			OrnitheXcraft.debug("late drop x" + Config.format(multiplier) + ": " + Drops.itemId(stack) + " " + Drops.count(stack) + " -> " + total);
		} finally {
			Drops.LATE_EXTRA.set(false);
		}
		cir.setReturnValue(last);
	}
}
