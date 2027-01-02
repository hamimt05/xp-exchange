package com.example.xpexchange.trade;

import com.example.xpexchange.ModRegistries;
import com.example.xpexchange.TradeConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The only place items are taken and XP is given. Runs on the server thread and looks up
 * everything itself; callers supply just the offer id and whether to sell in bulk.
 */
public final class TradeService {
    private static final double MAX_DISTANCE_SQR = 8.0 * 8.0;

    public static void sell(ServerPlayer player, Villager villager, Identifier offerId, boolean bulk) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        if (!canReach(player, villager)) {
            return;
        }
        TradeOffer offer = TradeManager.INSTANCE.offer(offerId).orElse(null);
        if (offer == null) {
            return;
        }
        if (villager.getVillagerData().level() < offer.level()) {
            player.sendOverlayMessage(Component.translatable("message.xpexchange.level_too_low", offer.level()));
            return;
        }

        Inventory inventory = player.getInventory();
        List<ItemStack> stacks = sellableStacks(inventory, offer);
        int owned = stacks.stream().mapToInt(ItemStack::getCount).sum();
        int stock = TraderState.remaining(villager, offerId, offer.maxUses());
        if (stock == 0) {
            player.sendOverlayMessage(Component.translatable("message.xpexchange.sold_out"));
            return;
        }
        int sales = Math.min(bulk ? stock : 1, owned / offer.count());
        if (sales == 0) {
            player.sendOverlayMessage(Component.translatable("message.xpexchange.not_enough",
                    offer.count(), new ItemStack(offer.item()).getHoverName()));
            return;
        }

        int remaining = sales * offer.count();
        for (ItemStack stack : stacks) {
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
            if (remaining == 0) {
                break;
            }
        }
        inventory.setChanged();
        // The open trading menu has no slots, so sync the inventory menu ourselves.
        player.inventoryMenu.broadcastChanges();

        TraderState.addUses(villager, offerId, sales);
        addTraderXp(villager, sales * offer.traderXp());

        int xp = sales * offer.xp();
        player.giveExperiencePoints(xp);
        player.sendOverlayMessage(Component.translatable("message.xpexchange.sold", xp));
        player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    /** Trader XP also makes the villager keep this job if its table is broken. */
    private static void addTraderXp(Villager villager, int amount) {
        int total = villager.getVillagerXp() + amount;
        villager.setVillagerXp(total);
        VillagerData data = villager.getVillagerData();
        int level = Levels.levelFor(total, TradeConfig.levelThresholds());
        if (level > data.level() && villager.level() instanceof ServerLevel world) {
            villager.setVillagerData(data.withLevel(level));
            world.sendParticles(ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getY() + 1.5,
                    villager.getZ(), 10, 0.3, 0.3, 0.3, 0.0);
            world.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES,
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    public static boolean canReach(Player player, Villager villager) {
        return isAvailableTrader(villager) && player.level() == villager.level()
                && player.distanceToSqr(villager) <= MAX_DISTANCE_SQR;
    }

    public static boolean isAvailableTrader(Villager villager) {
        return villager.isAlive() && !villager.isBaby() && !villager.isSleeping()
                && villager.getVillagerData().profession().is(ModRegistries.EXPERIENCE_TRADER_KEY);
    }

    /** Main inventory and off hand. Renamed, enchanted or otherwise modified items are never taken. */
    private static List<ItemStack> sellableStacks(Inventory inventory, TradeOffer offer) {
        List<ItemStack> candidates = new ArrayList<>(inventory.getNonEquipmentItems());
        candidates.add(inventory.getItem(Inventory.SLOT_OFFHAND));
        candidates.removeIf(stack -> stack.isEmpty() || stack.getItem() != offer.item()
                || !stack.getComponentsPatch().isEmpty());
        return candidates;
    }

    private TradeService() {}
}
