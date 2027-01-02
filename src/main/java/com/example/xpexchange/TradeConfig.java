package com.example.xpexchange;

import com.example.xpexchange.trade.PriceOverride;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraftforge.common.ForgeConfigSpec;
import org.slf4j.Logger;

/** config/xpexchange-common.toml. Only the server's copy affects trading. */
public final class TradeConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.IntValue RESTOCK_TICKS;
    private static final ForgeConfigSpec.IntValue APPRENTICE_XP;
    private static final ForgeConfigSpec.IntValue JOURNEYMAN_XP;
    private static final ForgeConfigSpec.IntValue EXPERT_XP;
    private static final ForgeConfigSpec.IntValue MASTER_XP;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> PRICE_OVERRIDES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        RESTOCK_TICKS = builder.comment("Game ticks until stock refills. 20 ticks = 1 second.")
                .defineInRange("restockTicks", 12000, 20, 1_000_000);
        APPRENTICE_XP = builder.comment("Trader XP needed for each level. Keep them in rising order.")
                .defineInRange("apprenticeXp", 10, 1, 30000);
        JOURNEYMAN_XP = builder.defineInRange("journeymanXp", 70, 1, 30000);
        EXPERT_XP = builder.defineInRange("expertXp", 150, 1, 30000);
        MASTER_XP = builder.defineInRange("masterXp", 250, 1, 30000);
        PRICE_OVERRIDES = builder.comment(
                        "Change a trade: \"trade id=items,xp\" or \"trade id=items,xp,stock\".",
                        "Example: [\"xpexchange:cobblestone=32,2\", \"xpexchange:nether_star=1,800,2\"]",
                        "Trade ids are xpexchange: plus a file name in data/xpexchange/xp_trades.")
                .defineListAllowEmpty("priceOverrides", List::of, entry -> entry instanceof String);
        SPEC = builder.build();
    }

    public static long restockTicks() {
        return RESTOCK_TICKS.get();
    }

    /** Trader XP for levels 2 to 5; a value lower than the one before it is raised to match. */
    public static int[] levelThresholds() {
        int[] t = {APPRENTICE_XP.get(), JOURNEYMAN_XP.get(), EXPERT_XP.get(), MASTER_XP.get()};
        for (int i = 1; i < t.length; i++) {
            t[i] = Math.max(t[i], t[i - 1]);
        }
        return t;
    }

    public static Map<String, PriceOverride> priceOverrides() {
        Map<String, PriceOverride> result = new HashMap<>();
        for (String entry : PRICE_OVERRIDES.get()) {
            PriceOverride.parse(entry).ifPresentOrElse(o -> result.put(o.trade(), o),
                    () -> LOGGER.warn("Ignoring invalid priceOverrides entry: {}", entry));
        }
        return result;
    }

    /** Changes when the config does, so open trading menus can close. */
    public static int fingerprint() {
        return Objects.hash(RESTOCK_TICKS.get(), APPRENTICE_XP.get(), JOURNEYMAN_XP.get(),
                EXPERT_XP.get(), MASTER_XP.get(), PRICE_OVERRIDES.get());
    }

    private TradeConfig() {}
}
