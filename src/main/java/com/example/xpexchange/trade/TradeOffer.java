package com.example.xpexchange.trade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

/** One trade, loaded from data/&lt;namespace&gt;/xp_trades/&lt;name&gt;.json. */
public record TradeOffer(Item item, int count, int xp, int level, int maxUses) {
    public static final Codec<TradeOffer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(TradeOffer::item),
            ExtraCodecs.intRange(1, 2304).fieldOf("count").forGetter(TradeOffer::count),
            ExtraCodecs.intRange(1, 100000).fieldOf("xp").forGetter(TradeOffer::xp),
            ExtraCodecs.intRange(1, 5).fieldOf("level").forGetter(TradeOffer::level),
            // Stock limit. Enforced from Phase 4.
            ExtraCodecs.intRange(1, 10000).fieldOf("max_uses").forGetter(TradeOffer::maxUses)
    ).apply(instance, TradeOffer::new));
}
