package com.example.shieldbreaker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;

public class ShieldBreakerClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            // Client side only, and only for the local player
            if (!world.isClient()) return ActionResult.PASS;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || player != client.player) return ActionResult.PASS;
            if (client.interactionManager == null) return ActionResult.PASS;

            // Target must be another player who is currently blocking
            if (!(entity instanceof PlayerEntity target)) return ActionResult.PASS;
            if (target == player || !target.isBlocking()) return ActionResult.PASS;

            // Only trigger when holding a sword
            if (!player.getMainHandStack().isIn(ItemTags.SWORDS)) return ActionResult.PASS;

            int axeSlot = findAxeInHotbar(player);
            if (axeSlot == -1) return ActionResult.PASS;

            int oldSlot = player.getInventory().getSelectedSlot();

            // Swap to the axe and hit with it (the held item is no longer a sword,
            // so this call won't trigger this callback again)
            player.getInventory().setSelectedSlot(axeSlot);
            client.interactionManager.attackEntity(player, target);

            // Swap back to the sword
            player.getInventory().setSelectedSlot(oldSlot);

            // Cancel the original sword hit; vanilla still plays the swing animation
            return ActionResult.FAIL;
        });
    }

    private static int findAxeInHotbar(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getStack(i).isIn(ItemTags.AXES)) return i;
        }
        return -1;
    }
}
