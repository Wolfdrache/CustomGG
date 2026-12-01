# CustomGgBg

CustomGgBg is a Paper plugin for Minecraft 1.19.3 that replaces the exact chat messages `gg` and `bg` with player-specific messages selected from a GUI or entered manually.

## Features

- Replaces chat messages only when a player sends exactly `gg` or `bg`.
- Lets players choose GG and BG messages from preset GUI menus.
- Supports custom GG and BG messages through commands and an anvil-based text input GUI.
- Supports Minecraft color formatting with `&` codes.
- Loads normal and special preset options from YAML files.
- Lets privileged players add new preset options at runtime.

## How It Works

When a player sends `gg` or `bg`, the plugin intercepts the chat event, looks up that player's configured replacement, translates `&` color codes, and sends the replacement instead.

Behavior examples:

- `gg` -> replaced with the player's GG message
- `BG` -> replaced with the player's BG message
- ` gg ` -> replaced after trimming whitespace
- `gg wp` -> not replaced
- `nice gg` -> not replaced

If a player has not configured anything yet, the plugin falls back to these defaults:

- GG: `&a&lGG`
- BG: `&c&lBG`

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/gg` | Opens the GG options GUI. | None |
| `/bg` | Opens the BG options GUI. | None |
| `/owngg` | Opens the custom GG input GUI. | `customggbg.ownggbg` |
| `/owngg <message...>` | Sets the player's GG replacement directly. | `customggbg.ownggbg` |
| `/ownbg` | Opens the custom BG input GUI. | `customggbg.ownggbg` |
| `/ownbg <message...>` | Sets the player's BG replacement directly. | `customggbg.ownggbg` |
| `/addoption <type>` | Opens the input GUI to add a new preset option. | `customggbg.addoption` |
| `/addoption <type> <message...>` | Adds a new preset option directly to the config file. | `customggbg.addoption` |

Valid `/addoption` types:

- `gg`
- `bg`
- `specialgg`
- `specialbg`

## Permissions

| Permission | Description | Default |
| --- | --- | --- |
| `customggbg.ownggbg` | Allows `/owngg` and `/ownbg`. | `op` |
| `customggbg.specialoptions` | Allows players to see and select special GUI options. | `op` |
| `customggbg.addoption` | Allows `/addoption`. | `op` |

## Configuration

The plugin creates and reads these files in its data folder:

- `ggOptions.yml`: regular GG and BG preset options
- `specialOptions.yml`: special GG and BG preset options for players with `customggbg.specialoptions`

If the regular option lists are empty, the plugin falls back to built-in defaults defined in code.

## Requirements

- Java 17
- Maven 3.8+
- Paper 1.19.3
- ProtocolLib installed on the server

The plugin shades AnvilGUI into the final jar, so only ProtocolLib is required alongside the plugin at runtime.

## Build

Build all modules from the project root:

```bash
mvn -B verify
```

The installable plugin jar is written to `customgg-plugin/target/`. The standalone
API jar is written to `customgg-api/target/`.

## API

CustomGG exposes `CustomGgService` through Bukkit's services manager, matching
the Party plugin's API structure. Add `customgg-api` to another plugin as a
provided dependency, then resolve the service:

```java
CustomGgService customGg = getServer()
        .getServicesManager()
        .load(CustomGgService.class);

if (customGg != null) {
    String message = customGg.getReplacement(player, true);
}
```

The service supports reading and updating selected replacements, favorites, and
bought options for the player's GG (`true`) or BG (`false`) message.

## Installation

1. Build the plugin with Maven.
2. Copy the generated jar from `customgg-plugin/target/` into your server's `plugins/` folder.
3. Install ProtocolLib on the same server.
4. Start or restart the server.

## Usage

1. Run `/gg` or `/bg` to open the preset selection GUI.
2. Run `/owngg` or `/ownbg` to enter a custom message in the anvil GUI.
3. Optionally set messages directly with `/owngg <message...>` or `/ownbg <message...>`.
4. Send `gg` or `bg` in chat to trigger the replacement.

Examples:

```text
/owngg &a&lGood Game
/ownbg &cUnlucky
/addoption gg &6Well played
/addoption specialbg &4No chance
```

## Notes And Limitations

- Player-selected GG and BG replacements are stored in memory only and are reset on server restart.
- Added preset options are written to the YAML config files and persist across restarts.
- Replacement only applies to chat messages that are exactly `gg` or `bg` after trimming and lowercasing.
- The plugin targets the Paper 1.19.3 API.
