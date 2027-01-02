package com.example.xpexchange.trade;

import com.example.xpexchange.TradeConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Holds the server's trade list. Reloaded by /reload; datapacks can add or override trades. */
public final class TradeManager extends SimpleJsonResourceReloadListener<TradeOffer> {
    public static final TradeManager INSTANCE = new TradeManager();

    private volatile Map<Identifier, TradeOffer> offers = Map.of();
    private volatile int revision;

    private TradeManager() {
        super(TradeOffer.CODEC, FileToIdConverter.json("xp_trades"));
    }

    @Override
    protected void apply(Map<Identifier, TradeOffer> loaded, ResourceManager resources, ProfilerFiller profiler) {
        offers = Map.copyOf(loaded);
        revision++;
    }

    /** The offer with any config price override applied. */
    public Optional<TradeOffer> offer(Identifier id) {
        return Optional.ofNullable(all().get(id));
    }

    public Map<Identifier, TradeOffer> all() {
        Map<String, PriceOverride> overrides = TradeConfig.priceOverrides();
        Map<Identifier, TradeOffer> result = new HashMap<>();
        offers.forEach((id, o) -> {
            PriceOverride change = overrides.get(id.toString());
            result.put(id, change == null ? o : new TradeOffer(o.item(), change.count(), change.xp(), o.level(),
                    change.maxUses() == null ? o.maxUses() : change.maxUses(), o.traderXp()));
        });
        return result;
    }

    /** Changes on every reload, so open menus built from the old list can be closed. */
    public int revision() {
        return revision;
    }
}
