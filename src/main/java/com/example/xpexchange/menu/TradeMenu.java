package com.example.xpexchange.menu;

import com.example.xpexchange.ModRegistries;
import com.example.xpexchange.TradeConfig;
import com.example.xpexchange.trade.Levels;
import com.example.xpexchange.trade.TradeManager;
import com.example.xpexchange.trade.TradeOffer;
import com.example.xpexchange.trade.TradeService;
import com.example.xpexchange.trade.TraderState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Trading menu without item slots. The client only ever sends a button number
 * (row * 2, plus 1 for "sell all"); the server decides what that means.
 */
public class TradeMenu extends AbstractContainerMenu {
    /** What the screen shows for one offer. */
    public record Row(Identifier id, Item item, int count, int xp, int level, int maxUses) {}

    private final List<Row> rows;
    private final DataSlot traderLevel = DataSlot.standalone();
    private final DataSlot traderXp = DataSlot.standalone();
    private final DataSlot nextLevelXp = DataSlot.standalone();
    private final List<DataSlot> stock = new ArrayList<>(); // sales left, one per row
    private final Villager villager; // null on the client
    private final int revision;
    private final int configFingerprint;
    private long lastTradeTick = -1;

    private TradeMenu(int containerId, List<Row> rows, Villager villager) {
        super(ModRegistries.TRADE_MENU.get(), containerId);
        this.rows = rows;
        this.villager = villager;
        this.revision = TradeManager.INSTANCE.revision();
        this.configFingerprint = villager == null ? 0 : TradeConfig.fingerprint();
        addDataSlot(traderLevel);
        addDataSlot(traderXp);
        addDataSlot(nextLevelXp);
        for (int i = 0; i < rows.size(); i++) {
            stock.add(addDataSlot(DataSlot.standalone()));
        }
        if (villager != null) {
            syncTrader();
        }
    }

    private void syncTrader() {
        traderLevel.set(villager.getVillagerData().level());
        // Data slots carry 16-bit values.
        traderXp.set(Math.min(villager.getVillagerXp(), Short.MAX_VALUE));
        nextLevelXp.set(Levels.nextLevelXp(villager.getVillagerData().level(), TradeConfig.levelThresholds()));
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            stock.get(i).set(TraderState.remaining(villager, row.id(), row.maxUses()));
        }
    }

    public int traderXp() {
        return traderXp.get();
    }

    public int nextLevelXp() {
        return nextLevelXp.get();
    }

    public int stock(int row) {
        return stock.get(row).get();
    }

    public static TradeMenu server(int containerId, List<Row> rows, Villager villager) {
        return new TradeMenu(containerId, rows, villager);
    }

    public static TradeMenu client(int containerId, Inventory inventory, FriendlyByteBuf data) {
        int size = data.readVarInt();
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            rows.add(new Row(data.readIdentifier(), BuiltInRegistries.ITEM.getValue(data.readIdentifier()),
                    data.readVarInt(), data.readVarInt(), data.readVarInt(), data.readVarInt()));
        }
        return new TradeMenu(containerId, rows, null);
    }

    public static List<Row> currentRows() {
        return TradeManager.INSTANCE.all().entrySet().stream()
                .map(e -> {
                    TradeOffer o = e.getValue();
                    return new Row(e.getKey(), o.item(), o.count(), o.xp(), o.level(), o.maxUses());
                })
                .sorted(Comparator.comparingInt(Row::level).thenComparing(r -> r.id().toString()))
                .toList();
    }

    public static void write(FriendlyByteBuf data, List<Row> rows) {
        data.writeVarInt(rows.size());
        for (Row row : rows) {
            data.writeIdentifier(row.id());
            data.writeIdentifier(BuiltInRegistries.ITEM.getKey(row.item()));
            data.writeVarInt(row.count());
            data.writeVarInt(row.xp());
            data.writeVarInt(row.level());
            data.writeVarInt(row.maxUses());
        }
    }

    public List<Row> rows() {
        return rows;
    }

    public int traderLevel() {
        return traderLevel.get();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer serverPlayer) || villager == null
                || button < 0 || button / 2 >= rows.size() || !stillValid(player)) {
            return false;
        }
        long now = villager.level().getGameTime();
        if (now == lastTradeTick) {
            return false; // at most one sale per tick
        }
        lastTradeTick = now;
        TradeService.sell(serverPlayer, villager, rows.get(button / 2).id(), button % 2 == 1);
        return true;
    }

    @Override
    public void broadcastChanges() {
        if (villager != null) {
            syncTrader();
            villager.getNavigation().stop();
        }
        super.broadcastChanges();
    }

    /** Closes the menu if the trader is gone or out of reach, or the trade list was reloaded. */
    @Override
    public boolean stillValid(Player player) {
        return villager == null || (player.isAlive() && revision == TradeManager.INSTANCE.revision()
                && configFingerprint == TradeConfig.fingerprint()
                && TradeService.canReach(player, villager));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }
}
