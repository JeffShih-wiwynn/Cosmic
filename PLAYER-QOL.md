# Cosmic Story player QoL

This deployment keeps the official Cosmic v1.1.3 client protocol and WZ data.

## Free resets

* `!apreset <str|dex|int|luk> <str|dex|int|luk>` moves one already-invested AP
  point between two different primary stats. HP/MP and unearned AP cannot be
  reset through this command.
* `!spreset` refunds only the SP levels currently invested in non-beginner,
  non-hidden skills, per skillbook. It does not create SP or alter job/level
  progression. The character is saved immediately after either command.

## Cash Shop policy

The server permits visual hair/face, expressions, chairs, pets, zero-stat cash
equipment, slot expansion and name/world services. It rejects cash packages,
random/gacha items, rate coupons, AP reset, safety/death protection and any
cash equipment carrying gameplay stats. Inventory/storage slot expansion is
handled by the existing server-side actions.

## NX cards

The official 100-NX (4031865) and 250-NX (4031866) cards are used. Normal/global
drop entries are tuned to 5% and 1% respectively; global drops are intentionally
not multiplied by `drop_rate` in official Cosmic, so these are their effective
rates. Selected slow-revival bosses drop twenty 250-NX cards once per kill.

## Deliberately unchanged

The requested permanent movement-speed +5 is not enabled: official v1.1.3 has
no safe persistent base-speed field, and a server-only stat injection risks
client movement synchronization. No client WZ/EXE modification is required.
