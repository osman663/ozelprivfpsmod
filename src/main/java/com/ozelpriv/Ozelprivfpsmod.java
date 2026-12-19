package com.ozelpriv;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Ozelprivfpsmod implements ModInitializer {
    @Override
    public void onInitialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (escape(player, world, stack)) {
                return TypedActionResult.success(stack, world.isClient());
            }
            return TypedActionResult.pass(stack);
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (escape(player, world, stack)) {
                return ActionResult.success(world.isClient());
            }
            return ActionResult.PASS;
        });
    }

    private static boolean escape(PlayerEntity player, World world, ItemStack stack) {
        if (!stack.isOf(Items.FIREWORK_ROCKET)) return false;
        BlockPos feet = player.getBlockPos();
        BlockPos head = feet.up();
        boolean feetWeb = world.getBlockState(feet).isOf(Blocks.COBWEB);
        boolean headWeb = world.getBlockState(head).isOf(Blocks.COBWEB);
        if (!feetWeb && !headWeb) return false;
        if (!world.isClient) {
            if (feetWeb) world.breakBlock(feet, false);
            if (headWeb) world.breakBlock(head, false);
            player.setVelocity(player.getRotationVector().multiply(1.5));
            player.velocityModified = true;
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return true;
    }
}
