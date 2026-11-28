package com.stunslam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Items;

public class StunSlamClient implements ClientModInitializer {
    private int maceSlot = -1;
    private int ticksLeft = -1;

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide()
                    && player.getMainHandItem().getItem() instanceof AxeItem
                    && entity instanceof Player target && target.isBlocking()) {
                for (int i = 0; i < 9; i++) {
                    if (player.getInventory().getItem(i).is(Items.MACE)) {
                        maceSlot = i;
                        ticksLeft = 1;
                        break;
                    }
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || ticksLeft < 0) return;
            if (ticksLeft-- == 0) {
                client.player.getInventory().setSelectedSlot(maceSlot);
                ticksLeft = -1;
            }
        });
    }
}
