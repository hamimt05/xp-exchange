package com.example.xpexchange.trade;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Right-click with a tradable item sells one bundle; sneak + right-click sells all.
 * A temporary way to trade until the Phase 3 screen.
 */
public final class TradeEvents {
    public static void register() {
        AddReloadListenerEvent.BUS.addListener(event -> event.addListener(TradeManager.INSTANCE));
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(TradeEvents::onInteract);
    }

    /** Returning true cancels the vanilla interaction. */
    private static boolean onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getTarget() instanceof Villager villager)
                || !TradeService.isAvailableTrader(villager)) {
            return false;
        }
        ItemStack held = event.getItemStack();
        if (held.isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.xpexchange.hold_item"));
        } else {
            var offer = TradeManager.INSTANCE
                    .offerFor(held.getItem(), villager.getVillagerData().level(), held.getCount())
                    .orElse(null);
            if (offer == null) {
                return false; // name tags, leads and so on keep working
            }
            TradeService.sell(player, villager, offer, player.isShiftKeyDown());
        }
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        return true;
    }

    private TradeEvents() {}
}
