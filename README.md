# CustomGgBg

CustomGgBg is a Paper plugin for Minecraft 1.19.x that replaces exact chat messages `gg` and `bg` with per-player custom text.

## What It Does

- Replaces a player's exact `gg` message with their selected custom GG text.
- Replaces a player's exact `bg` message with their selected custom BG text.
- Provides preset GUI options for both GG and BG.
- Provides advanced own-message GUIs (`/owngg`, `/ownbg`) for custom text input.
- Supports Minecraft color codes using `&` (for example `&a`, `&c`, `&e`).

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/gg` | Opens GUI with GG presets. | None |
| `/bg` | Opens GUI with BG presets. | None |
| `/owngg` | Opens GUI to set your own GG message. | `customggbg.ownggbg` |
| `/ownbg` | Opens GUI to set your own BG message. You can also pass text directly: `/ownbg <text>`. | `customggbg.ownggbg` |

## Permission

- `customggbg.ownggbg`: allows players to use `/owngg` and `/ownbg`.
- Default: `op`

## Requirements

- Java 17 JDK
- Maven
- Paper server (API version 1.19)

## Build

From the project root:

```bash
mvn -B verify
```

Generated plugin jar:

- `target/CustomGgBg-<version>.jar`

## Install On Server

1. Build the project.
2. Copy the jar from `target/` into your Paper server `plugins/` folder.
3. Start or restart the server.

## Behavior Notes

- Message replacement is case-insensitive for trigger words (`gg` and `bg`).
- Replacement only happens when the full trimmed chat message is exactly `gg` or `bg`.
- If a player has not configured custom text, the default stays `gg` or `bg`.
- Custom selections are currently in-memory only and are reset on server restart.
