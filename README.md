# XP Exchange

Forge mod for Minecraft 26.4.1 (Forge 68.0.4, Java 25).

Build: GitHub Actions, or `gradle build`. The jar is in the run's artifacts.

Phases 1-2: Experience Table, Experience Trader, and server-side trading.

Right-click a trader holding a tradable item to sell one bundle; sneak + right-click to sell all.
Trades are in `data/xpexchange/xp_trades/`; a datapack can override or add them, then `/reload`.
The GUI, villager levelling and stock limits are not implemented yet.
