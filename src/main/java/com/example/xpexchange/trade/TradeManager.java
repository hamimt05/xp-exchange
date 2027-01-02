package com.example.xpexchange.trade;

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

    public Optional<TradeOffer> offer(Identifier id) {
        return Optional.ofNullable(offers.get(id));
    }

    public Map<Identifier, TradeOffer> all() {
        return offers;
    }

    /** Changes on every reload, so open menus built from the old list can be closed. */
    public int revision() {
        return revision;
    }
}
