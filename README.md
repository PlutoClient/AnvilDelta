# AnvilDelta

Compare two Minecraft Java region backups offline. See changed chunk payloads, header issues, save times and block coordinates on a 32×32 map.

**[Download the ZIP](https://github.com/PlutoClient/AnvilDelta/archive/refs/heads/main.zip)** · [Report a problem](https://github.com/PlutoClient/AnvilDelta/issues)

Extract the entire folder, then open **index.html** in a current desktop Chrome, Edge or Firefox. Keep **engine.js** beside it. The demo loads automatically. No server, game installation, sign-in or network connection is required. This is a companion tool, so it stays outside your mods folder.

## Check a backup

1. Select the older and newer copies of a single region such as `region/r.-1.2.mca`. Match the dimension, directory type and filename. Use stable copies from a stopped game or server.
2. Compare. North is up, west is left. Select a tile for the inclusive block range or use the filter below the map.
3. Export the CSV for all 1,024 slots. Timestamps come from each header in UTC. Zero means unknown.

A move between sectors and changes in padding are ignored. A change in the compression marker or payload counts as a rewrite. This does **not** prove any specific block changed. The synthetic demo only exercises container layout.

The reader checks sector bounds, overlaps and record lengths. It cannot decode NBT, validate terrain, repair chunks, or compare external .mcc payloads. Each file is limited to 128 MiB. Original files are only read.

[Region format reference](https://minecraft.wiki/w/Region_file_format)

## Development

The calculations live in `engine.js`. The page contains the interface and local export logic. Run the tests with Node.js 22 or newer from the extracted folder.

```sh
node --test test.cjs
```

When reporting a bug, include your browser, the steps and a small synthetic example. Keep private world data and third-party assets out of issues. Pull requests with a regression test are welcome.

MIT licensed. Independent project, unaffiliated with Mojang or Microsoft.
