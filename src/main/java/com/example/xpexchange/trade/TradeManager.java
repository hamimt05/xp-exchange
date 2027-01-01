package com.example.xpexchange.trade;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

/** Holds the server's trade list. Reloaded by /reload; datapacks can add or override trades. */
public final class TradeManager extends SimpleJsonResourceReloadListener<TradeOffer> {
    public static final TradeManager INSTANCE = new TradeManager();

    private volatile Map<Identifier, TradeOffer> offers = Map.of();

    private TradeManager() {
        super(TradeOffer.CODEC, FileToIdConverter.json("xp_trades"));
    }

    @Override
    protected void apply(Map<Identifier, TradeOffer> loaded, ResourceManager resources, ProfilerFiller profiler) {
        offers = Map.copyOf(loaded);
    }

    public Optional<TradeOffer> offer(Identifier id) {
        return Optional.ofNullable(offers.get(id));
    }

    /**
     * Picks the offer for a right-click. Among unlocked offers for the item, takes the biggest bundle
     * the held stack covers, otherwise the smallest. If all are locked, returns one so the player is told.
     */
    public Optional<Identifier> offerFor(Item item, int villagerLevel, int heldCount) {
        Comparator<Map.Entry<Identifier, TradeOffer>> preference = Comparator
                .<Map.Entry<Identifier, TradeOffer>, Boolean>comparing(e -> e.getValue().level() > villagerLevel)
                .thenComparing(e -> e.getValue().count() > heldCount)
                .thenComparingInt(e -> e.getValue().count() > heldCount
                        ? e.getValue().count() : -e.getValue().count())
                .thenComparing(e -> e.getKey().toString());
        return offers.entrySet().stream()
                .filter(entry -> entry.getValue().item() == item)
                .min(preference)
                .map(Map.Entry::getKey);
    }
}
