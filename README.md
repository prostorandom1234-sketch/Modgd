# Modgd Bot

Client-side Fabric mod for Minecraft **1.21.11**. It adds a basic chat-controlled survival bot and forwards mining commands to Baritone.

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.19.3 or newer
- Fabric API 0.141.7+1.21.11
- Baritone build for Minecraft 1.21.11 for `#mine`, `#stop`, movement, and pathfinding

## Install

Copy `dist/modgd-1.21.11-bot.jar` into the Minecraft `mods` folder together with Fabric API and Baritone.

## Commands

- `@startbot`, `startbot`, or `/startbot` — enable basic survival.
- `@endbot`, `endbot`, or `/endbot` — disable survival and stop Baritone.
- `#mine oak_log` — mine oak logs with Baritone.
- `#mine 64 oak_log` — mine until 64 oak logs are collected.
- `#stop` — stop the current Baritone task without disabling survival.

While enabled, the bot eats food from the offhand or hotbar when hunger is low or health is low, and requests respawn after death. Baritone handles movement, mining, and other pathfinding tasks.

This is a basic survival helper, not a complete Altoclef replacement. It does not include combat, building, advanced hazard avoidance, or automatic crafting.

## Build

```bash
./gradlew build
```

The mod jar is written to `build/libs`. A prebuilt jar is included in `dist` for installation.
