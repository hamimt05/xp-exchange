package com.example.xpexchange.trade;

import com.example.xpexchange.menu.TradeMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Right-click opens the trading screen. Sneaking, name tags and leads keep their vanilla use. */
public final class TradeEvents {
    public static void register() {
        AddReloadListenerEvent.BUS.addListener(event -> event.addListener(TradeManager.INSTANCE));
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(TradeEvents::onInteract);
    }

    /** Returning true cancels the vanilla interaction. */
    private static boolean onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || player.isShiftKeyDown() || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getTarget() instanceof Villager villager)
                || !TradeService.isAvailableTrader(villager)) {
            return false;
        }
        ItemStack held = event.getItemStack();
        if (held.getItem() == Items.NAME_TAG || held.getItem() == Items.LEAD) {
            return false;
        }
        var rows = TradeMenu.currentRows();
        player.openMenu(new SimpleMenuProvider(
                        (id, inventory, opener) -> TradeMenu.server(id, rows, villager),
                        Component.translatable("entity.minecraft.villager.xpexchange.experience_trader")),
                data -> TradeMenu.write(data, rows));
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        return true;
    }

    private TradeEvents() {}
}
