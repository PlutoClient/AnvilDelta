# AnvilDelta · Fabric

**[Download AnvilDelta-1.0.0+mc1.21.1.jar](https://github.com/PlutoClient/AnvilDelta/raw/refs/heads/main/downloads/AnvilDelta-1.0.0+mc1.21.1.jar)** · [Report a bug](https://github.com/PlutoClient/AnvilDelta/issues) · [Original browser edition](BROWSER.md)

Client-side mod for **Minecraft Java Edition 1.21.1**, Java 21. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or newer, then place this JAR and [Fabric API 0.116.5 for 1.21.1](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.116.5+1.21.1/fabric-api-0.116.5+1.21.1.jar) in your instance's `mods` directory. Launch the Fabric profile. No installation on the server is needed.

In a world, type **`/anvildelta`** in chat or assign **Open AnvilDelta** in Options → Controls → Key Binds → Miscellaneous. The shortcut starts unbound. The slash command is registered on the client. Use the wheel or arrow buttons to scroll. **Folder** opens the local `anvildelta/` directory under the instance root, where exports are written with unique filenames.

![AnvilDelta screen in Minecraft Java 1.21.1](preview.png)

## Using the mod

Compare two Java region backups without writing to your saves. The map shows all 1,024 slots, including negative region coordinates.

1. Open the screen and drag an older `r.X.Z.mca` file onto the Minecraft window, then drag the newer copy with the same filename. Use closed backups from the same world, dimension and folder type.
2. Alternatively click **Folder**, put matching copies into `old/` and `new/`, type the filename, then choose **From folder**.
3. Hover a cell to see save times, click it for block coordinates or type a state like `Missing` and select **Filter**. Use `all` to include unchanged slots. **CSV** writes a report for all 1,024 slots.

Green means new, red missing, amber rewritten, purple timestamp only, blue external and pink needs inspection. Header checks catch overlaps, bad ranges and invalid lengths. Changes to compression count as rewrites. This does not decode individual blocks, compare external .mcc data or repair saves. Limit 128 MiB per copy. Use Reset for a new pair.

## Verification and development

SHA-256 of the prebuilt mod:

```text
4c0cc5d9ab4830e543899caff0fb538e2b18f7ecd540aa3f3386438d74bbeaae
```

The published JAR was compiled with Java 21 and remapped from Yarn names to Fabric intermediary with Tiny Remapper. The repository also includes a Loom build for development. With JDK 21 and Gradle 8.12, run `gradle build` for the remapped JAR under `build/libs` and `gradle runClient` for a development client. Use the regular JAR, not the sources archive.

Run the Java checks independently from the repository root with a JDK:
```sh
javac -encoding UTF-8 -d build/checks src/main/java/dev/plutoclient/anvildelta/Core.java src/test/java/dev/plutoclient/anvildelta/Checks.java
java -ea -cp build/checks dev.plutoclient.anvildelta.Checks
```

This independent community mod is MIT licensed. It is not affiliated with Mojang or Microsoft. Keep private world data and third-party assets out of bug reports.
