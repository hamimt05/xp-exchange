# XP Exchange

Forge mod for Minecraft 26.4.1 (Forge 68.0.4, Java 25).

Build: GitHub Actions, or `gradle build`. The jar is in the run's artifacts.

Phases 1-5: Experience Table, Experience Trader, server-side trading and the trading screen.

Right-click the trader to open the screen. "Sell" sells one bundle, "All" sells every full bundle.
Sneak + right-click keeps the vanilla behaviour, as do name tags and leads.
Trades are in `data/xpexchange/xp_trades/`; a datapack can override or add them, then `/reload`.
Each trade has limited stock, refilled 10 minutes of game time after the first sale since the last refill.
Selling levels the trader up at 10, 70, 150 and 250 trader XP. Stock and progress are saved with the villager.

## Config
`config/xpexchange-common.toml` (created on first start) sets the restock time, level thresholds and price overrides.
On a server, edit the server's file.

## Testing
Automated tests (price table, level thresholds, override parsing) run with `gradle build`.
In-game and multiplayer checks are manual: see TESTING.md.
