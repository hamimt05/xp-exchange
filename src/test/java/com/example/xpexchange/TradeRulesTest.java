package com.example.xpexchange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.xpexchange.trade.Levels;
import com.example.xpexchange.trade.PriceOverride;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class TradeRulesTest {
    private static final int[] THRESHOLDS = {10, 70, 150, 250};

    @Test
    void levelsChangeExactlyAtThresholds() {
        int[] xp = {0, 9, 10, 69, 70, 149, 150, 249, 250, 30000};
        int[] level = {1, 1, 2, 2, 3, 3, 4, 4, 5, 5};
        for (int i = 0; i < xp.length; i++) {
            assertEquals(level[i], Levels.levelFor(xp[i], THRESHOLDS), "xp " + xp[i]);
        }
        assertEquals(10, Levels.nextLevelXp(1, THRESHOLDS));
        assertEquals(0, Levels.nextLevelXp(5, THRESHOLDS));
    }

    @Test
    void priceOverridesAreParsedAndBadOnesRejected() {
        assertEquals(new PriceOverride("xpexchange:dirt", 32, 5, null),
                PriceOverride.parse("xpexchange:dirt=32,5").orElseThrow());
        assertEquals(7, PriceOverride.parse(" xpexchange:dirt = 1 , 2 , 7 ").orElseThrow().maxUses());
        for (String bad : List.of("", "dirt=1,2", "xpexchange:dirt=0,2", "xpexchange:dirt=1,0",
                "xpexchange:dirt=1,-2", "xpexchange:dirt=1,2,0", "xpexchange:dirt=9999,2", "xpexchange:dirt=1")) {
            assertTrue(PriceOverride.parse(bad).isEmpty(), bad);
        }
    }

    /** "item count xp level" for every default trade, from the design price table. */
    @Test
    void tradeFilesMatchThePriceTable() throws IOException {
        String table = """
                cobblestone 64 2 1,dirt 64 1 1,sand 64 2 1,oak_log 32 3 1,coal 16 5 1,rotten_flesh 32 4 1,bone 16 5 1,
                string 16 5 1,copper_ingot 16 12 2,iron_ingot 16 20 2,gold_ingot 8 20 2,redstone 32 12 2,
                lapis_lazuli 16 12 2,quartz 16 15 2,leather 16 12 2,gunpowder 16 15 2,diamond 1 15 3,emerald 4 20 3,
                amethyst_shard 16 15 3,blaze_rod 8 35 3,ender_pearl 8 30 3,slime_ball 16 20 3,obsidian 8 25 3,
                diamond 8 120 4,netherite_scrap 2 100 4,ghast_tear 4 80 4,phantom_membrane 8 60 4,shulker_shell 2 100 4,
                wither_skeleton_skull 1 100 4,nether_star 1 1000 5,dragon_breath 16 200 5,echo_shard 4 150 5,
                heart_of_the_sea 1 250 5,ancient_debris 8 200 5""";
        List<String> expected = Stream.of(table.split(",")).map(String::strip).sorted().toList();
        List<String> actual = new ArrayList<>();
        try (Stream<Path> files = Files.list(Path.of("src/main/resources/data/xpexchange/xp_trades"))) {
            for (Path file : files.toList()) {
                String json = Files.readString(file);
                actual.add(field(json, "\"item\": \"minecraft:([a-z_]+)\"") + " " + field(json, "\"count\": (\\d+)")
                        + " " + field(json, "\"xp\": (\\d+)") + " " + field(json, "\"level\": (\\d+)"));
            }
        }
        assertEquals(expected, actual.stream().sorted().toList());
    }

    private static String field(String json, String pattern) {
        Matcher m = Pattern.compile("\\"" + pattern).matcher(json);
        assertTrue(m.find(), pattern);
        return m.group(1);
    }
}
