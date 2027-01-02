# Manual test checklist

## Config (single player)
- [ ] Start the game once; `config/xpexchange-common.toml` exists.
- [ ] Set `priceOverrides = ["xpexchange:cobblestone=32,2"]`. The screen shows 32 cobblestone and takes 32.
- [ ] Set `restockTicks = 200`. A sold-out trade refills after about 10 seconds.
- [ ] Add an invalid entry such as `"abc"`. The game runs and the log warns about it.

## Persistence
- [ ] Sell a few times, quit, reopen: level, stock and job are unchanged.
- [ ] Walk far away until the chunk unloads, return: unchanged.

## Multiplayer (dedicated server with two players, mod installed on server and both clients)
- [ ] The server starts without a crash.
- [ ] Both players open the same trader. One sells; the other's stock count drops.
- [ ] Both sell the last bundle at once. Only one gets XP and loses items.
- [ ] Press Sell very fast. Items taken and XP given always match.
- [ ] Kill the trader while the other player has the screen open: it closes.
- [ ] A client with a different config still sees the server's prices.
