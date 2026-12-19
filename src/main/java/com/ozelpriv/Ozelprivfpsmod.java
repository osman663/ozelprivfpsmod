package com.ozelpriv;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;

public class Ozelprivfpsmod implements ModInitializer {
    @Override
    public void onInitialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!stack.isOf(Items.FIREWORK_ROCKET)) {
                return TypedActionResult.pass(stack);
            }
            BlockPos feet = player.getBlockPos();
            BlockPos head = feet.up();
            boolean feetWeb = world.getBlockState(feet).isOf(Blocks.COBWEB);
            boolean headWeb = world.getBlockState(head).isOf(Blocks.COBWEB);
            if (!feetWeb && !headWeb) {
                return TypedActionResult.pass(stack);
            }
            if (!world.isClient) {
                if (feetWeb) world.breakBlock(feet, false);
                if (headWeb) world.breakBlock(head, false);
                player.setVelocity(player.getRotationVector().multiply(1.5));
                player.velocityModified = true;
                if (!player.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        });
    }
}
