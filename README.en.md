# Mori's Item Counter

**English** | [日本語](README.md)

A client-only Minecraft Forge mod that shows how many of the item in your main hand you have across your inventory. Check your remaining building blocks or track materials as you collect them.

![English HUD showing 129 stone as 2 stacks and 1 item](docs/verification/hud-en-us.png)

## Requirements

| Component | Version |
| --- | --- |
| Minecraft Java Edition | 1.21.11 |
| Minecraft Forge | Built and tested with 61.2.4 |
| Java | 21 |

Install the mod on the client. No server installation is required. This project uses Forge; it does not include a Fabric version.

## Features

- Detects the item in your main hand.
- Counts matching items across your inventory.
- Displays the item icon and name, including custom names.
- Displays the total number of items you own.
- Converts the total into full stacks and remaining items.
- Updates from the current client inventory every rendered frame.
- Hides automatically when your main hand is empty.
- Includes English and Japanese translations.
- Toggles with a configurable key and remembers visibility after restarting.
- Choose any of the four screen corners for the HUD and remember the position after restarting.

## Download and install

**[Download the JAR from GitHub Releases](https://github.com/Taiju33/Mori-s-Item-Counter/releases/latest)**

To use the mod, download the released JAR and place it in your Minecraft installation. You do not need to clone this repository or build the project.

1. Set up Minecraft 1.21.11 with Forge 61.2.4.
2. Open [GitHub Releases](https://github.com/Taiju33/Mori-s-Item-Counter/releases/latest) and expand **Assets** for a release compatible with Minecraft 1.21.11.
3. Download the `.jar` asset, such as `moris_item_counter-1.0.1.jar` for version 1.0.1.
4. Copy the downloaded JAR into the `mods` folder of the Minecraft installation you use with Forge.
5. Launch the Forge profile and enter a world. Hold an item to display the counter, and press **I** to toggle it.

The installable file is the `.jar` listed under **Assets**. GitHub's **Source code (zip)** and **Source code (tar.gz)** archives contain the source project for developers. Place the downloaded JAR in `mods` without extracting it.

## Usage

Hold an item in your main hand to display the counter in the selected corner. The default is top left. Press **I** to show or hide it.

Press **O** to cycle through **top left → top right → bottom left → bottom right → top left**. The HUD stays anchored to the selected corner when the window size, GUI scale, or item name length changes.

Change the keys in **Options → Controls → Key Binds → Mori's Item Counter**, under **Toggle item counter** and **Change item counter position**.

Example with 130 stone and a maximum stack size of 64:

```text
Stone
Total: 130 items
2 stacks + 2 items
```

The HUD follows Minecraft's language setting. English and Japanese are included; other languages fall back to English for the mod's labels.

Visibility is saved as `hudVisible` and position as `hudPosition` in `config/moris_item_counter-client.toml`. Both persist after restarting. You can also edit the position in this file while the game is closed.

| `hudPosition` value | Corner |
| --- | --- |
| `TOP_LEFT` | Top left (default) |
| `TOP_RIGHT` | Top right |
| `BOTTOM_LEFT` | Bottom left |
| `BOTTOM_RIGHT` | Bottom right |

The HUD also hides while a screen is open, when F1 hides the game HUD, while spectating, or while dead. Typing I or O in chat does not change visibility or position.

## Screenshot

![Mori's Item Counter showing 129 stone with the Japanese HUD](Screenshots/Item-Counter.png)

## Counting rules

| Rule | Behavior |
| --- | --- |
| Included slots | Hotbar, main inventory, offhand, and equipment slots |
| Matching | Same item ID; custom names, durability, and enchantments do not separate the counts |
| Excluded contents | Chests, ender chests, items inside shulker boxes or bundles, crafting slots, and items held by the cursor |
| Stack display | Full stacks plus the remainder, based on the held item's maximum stack size; not the number of occupied slots |
| Other stack sizes | Supports 16-item stacks and items that cannot stack |
| Updates | Uses the latest client inventory; on a server, updates depend on inventory synchronization |

The main-hand stack is already included in the inventory and is counted once. Container items themselves can be counted, but their contents are not inspected.

## For developers: build and run

To modify the mod or build it from source, run these commands from the project root with Java 21 installed.

Windows / PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

macOS / Linux / Bash:

```bash
bash ./gradlew build
bash ./gradlew runClient
```

Build output: `build/libs/moris_item_counter-1.0.1.jar`

`build` also runs the inventory and HUD position checks. To run only those checks on Windows:

```powershell
.\gradlew.bat verifyItemCounter
.\gradlew.bat verifyHudPosition
```

On macOS or Linux, use `bash ./gradlew verifyItemCounter` and `bash ./gradlew verifyHudPosition`.

The checks use real Minecraft inventories to cover double counting, unrelated items, offhand and equipment slots, custom names and durability, inventory changes, an empty hand, maximum stack sizes of 64/16/1, and a full inventory.

HUD position checks cover all four corners with different screen sizes and panel widths, nonnegative placement on small screens, and cycling through the positions.

### Publish a downloadable JAR

Build the project, then attach `build/libs/moris_item_counter-1.0.1.jar` as an asset to a [GitHub Release](https://github.com/Taiju33/Mori-s-Item-Counter/releases) and publish the release. Include the supported Minecraft and Forge versions in the release notes. The download link above points to the latest published release; its JAR must be attached for users to download it.

## Project structure

```text
src/
├── main/
│   ├── java/com/mori/itemcounter/
│   │   ├── ItemCounterClient.java
│   │   ├── ItemCounterConfig.java
│   │   ├── hud/
│   │   │   ├── HudPosition.java
│   │   │   └── ItemCounterHud.java
│   │   └── service/ItemCountService.java
│   └── resources/
│       ├── META-INF/mods.toml
│       ├── pack.mcmeta
│       └── assets/moris_item_counter/
│           ├── icon.png
│           └── lang/
│               ├── en_us.json
│               └── ja_jp.json
└── test/java/com/mori/itemcounter/
    ├── hud/HudPositionChecks.java
    └── service/ItemCountServiceChecks.java
```

## Verification

Version 1.0.1 passes the build, inventory checks, and HUD position checks. The O key, position persistence across a restart, and rendering in all four corners have not been checked manually in game. The in-game record below applies to version 1.0.0.

In-game checks were performed on December 11, 2026, using the development client in singleplayer. Confirmed behavior includes stone totals changing from 130 to 129 after dropping an item, offhand counting, empty-hand hiding, item switching, 17 ender pearls displaying as 1 stack plus 1 item, English/Japanese labels, I/F1 toggles, chat input handling, and visibility persistence across a restart.

See the [verification record in Japanese](docs/verification/README.md) for details and screenshots. Multiplayer, compatibility with other mods, actual key rebinding, GUI scale changes, and death/spectator behavior have not been verified through in-game checks.

For additional manual checks:

1. Split 130 stone between the hotbar and main inventory, then select stone. Check for 130 items and 2 stacks plus 2 items.
2. Place, collect, or drop stone and confirm that the total updates. Switch to another item and check its name and count.
3. Move stone to the offhand and confirm the total stays the same. Move it to a chest and confirm it decreases.
4. Check 17 ender pearls and two swords. Confirm that differently named or damaged items of the same type are combined.
5. Check hiding with an empty hand, F1, menus, death, and spectator mode, then return to normal play.
6. Toggle with I, rebind the key, restart the client, and confirm chat typing does not change visibility.
7. Switch between English (US) and Japanese and check the HUD, key binding label, and toggle messages.
8. Change GUI scale and window size and check that long item names fit within the available width.
9. Cycle through all four corners with O. Check key rebinding, English/Japanese position messages, chat input handling, and position persistence across a restart. At each corner, change GUI scale and window size and switch to an item with a long name to check that the HUD stays on screen.

## License

The mod's original code and assets are **All Rights Reserved**. See [LICENSE](LICENSE). Files supplied with the Forge MDK retain their respective licenses; see [LICENSE.txt](LICENSE.txt).
