package com.ozelpriv;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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
        boolean inWeb = world.getBlockState(feet).isOf(Blocks.COBWEB)
                || world.getBlockState(head).isOf(Blocks.COBWEB);
        if (!inWeb) return false;

        Vec3d dir = player.getRotationVector().normalize();
        double[] distances = {3.0, 2.0, 1.0};
        for (double d : distances) {
            Vec3d delta = dir.multiply(d);
            if (world.isSpaceEmpty(player, player.getBoundingBox().offset(delta))) {
                if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                    sp.requestTeleport(sp.getX() + delta.x, sp.getY() + delta.y, sp.getZ() + delta.z);
                    sp.setVelocity(dir.multiply(0.6));
                    sp.velocityModified = true;
                    if (!sp.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }
                }
                return true;
            }
        }
        return false;
    }
}
