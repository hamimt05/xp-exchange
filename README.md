# XP Exchange

Forge mod for Minecraft 26.4.1 (Forge 68.0.4, Java 25).

Build: GitHub Actions, or `gradle build`. The jar is in the run's artifacts.

Phases 1-3: Experience Table, Experience Trader, server-side trading and the trading screen.

Right-click the trader to open the screen. "Sell" sells one bundle, "All" sells every full bundle.
Sneak + right-click keeps the vanilla behaviour, as do name tags and leads.
Trades are in `data/xpexchange/xp_trades/`; a datapack can override or add them, then `/reload`.
Villager levelling and stock limits are not implemented yet.
