# CustomGgBg

CustomGgBg is a Paper plugin for Minecraft 1.19.3 that lets each player replace the exact chat messages `gg` and `bg` with their own preset or custom text.

## Features

- Per-player replacement for the exact messages `gg` and `bg`.
- Preset selection GUIs for both GG and BG messages.
- Custom-message commands that can open an input GUI or accept text directly.
- Support for Minecraft color codes using `&`, such as `&a`, `&c`, and `&e`.
- Sensible fallback behavior: if no custom value is set, the original `gg` or `bg` message is sent.

## How It Works

When a player sends a chat message that is exactly `gg` or exactly `bg` after trimming whitespace and ignoring case, the plugin replaces that message with the player's configured value.

Examples:

- `gg` -> replaced with the player's configured GG message
- `BG` -> replaced with the player's configured BG message
- `gg wp` -> not replaced
- `nice gg` -> not replaced

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/gg` | Opens the GG preset GUI. | None |
| `/bg` | Opens the BG preset GUI. | None |
| `/owngg` | Opens the custom GG input GUI when used without arguments. | `customggbg.ownggbg` |
| `/owngg <message...>` | Sets the player's GG replacement directly. | `customggbg.ownggbg` |
| `/ownbg` | Opens the custom BG input GUI when used without arguments. | `customggbg.ownggbg` |
| `/ownbg <message...>` | Sets the player's BG replacement directly. | `customggbg.ownggbg` |

## Preset Options

GG presets include values such as:

- `gg`
- `ggs`
- `gg wp`
- `good game`
- `good game, well played`
- colored presets like `&agg` and `&dgg wp`

BG presets include values such as:

- `bg`
- `bgs`
- `undeserved`
- `bad game`
- `bad game, undeserved`
- colored presets like `&cbg`, `&4bad game`, and `&6oof`

## Permission

- `customggbg.ownggbg`: allows use of `/owngg` and `/ownbg`
- Default: `op`

## Requirements

- Java 17
- Maven 3.8+
- Paper 1.19.3
- ProtocolLib on the server at runtime

## Build

Run from the project root:

```bash
mvn -B verify
```

The built plugin jar is generated under `target/`.

## Installation

1. Build the plugin with Maven.
2. Copy the generated jar from `target/` into your server's `plugins/` folder.
3. Install ProtocolLib in the same server.
4. Start or restart the Paper server.

## Usage

1. Use `/gg` or `/bg` to choose from preset options.
2. Use `/owngg` or `/ownbg` to open the custom input GUI.
3. Use `/owngg <message...>` or `/ownbg <message...>` to set values directly from chat commands.
4. Send `gg` or `bg` in chat to trigger replacement.

Examples:

```text
/owngg &aGood game
/ownbg &cUnlucky
```

## Current Limitations

- Player selections are stored in memory only and are lost on server restart.
- Replacement only applies to messages that are exactly `gg` or `bg`.
- The plugin currently targets the Paper 1.19.3 API.
