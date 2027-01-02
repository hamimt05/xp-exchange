package com.example.xpexchange.trade;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A config entry such as "xpexchange:cobblestone=64,2" or "xpexchange:cobblestone=64,2,16". */
public record PriceOverride(String trade, int count, int xp, Integer maxUses) {
    private static final Pattern FORMAT = Pattern.compile(
            "\\s*([a-z0-9_.-]+:[a-z0-9_./-]+)\\s*=\\s*(\\d{1,6})\\s*,\\s*(\\d{1,6})\\s*(?:,\\s*(\\d{1,6})\\s*)?");

    /** Empty if the entry is malformed or a number is out of range. */
    public static Optional<PriceOverride> parse(String entry) {
        Matcher m = FORMAT.matcher(entry);
        if (!m.matches()) {
            return Optional.empty();
        }
        int count = Integer.parseInt(m.group(2));
        int xp = Integer.parseInt(m.group(3));
        Integer maxUses = m.group(4) == null ? null : Integer.valueOf(m.group(4));
        if (count < 1 || count > 2304 || xp < 1 || xp > 100000
                || (maxUses != null && (maxUses < 1 || maxUses > 10000))) {
            return Optional.empty();
        }
        return Optional.of(new PriceOverride(m.group(1), count, xp, maxUses));
    }
}
