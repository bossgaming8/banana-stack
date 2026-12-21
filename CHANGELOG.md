# Changelog

## 1.0.2 (Minecraft 26.4)

New message colours to match the server's chat. Nothing changes in how riding and stacking work.

- Names are white; the action-bar words and the dots between them are a quiet grey (`Riding Bhored · Shift to hop off`).
- Chat lines start with `[Stack]` and use a light grey, with buttons (`/stack off`, `Turn off`) in aqua and underlined.
- No gold, yellow or orange text, and nothing bold.

## 1.0.1 (Minecraft 26.4)

Updated for Minecraft 26.4. Nothing changes in how riding and stacking work.

- Permission checks now use the permission system built into Fabric API, so the separate permissions library is gone. The nodes are written `bananastack:ride`, `bananastack:carry`, `bananastack:command` and `bananastack:command.reload`.

## 1.0.0 (Minecraft 26.3)

The first release.

- Walk up behind a player and right-click them with an empty hand to ride on their head.
- Right-click the bottom of a stack to climb to the top. Stacks can be as tall as the server allows.
- Press Shift to hop off; riders land on the ground beside the stack. At the bottom, Shift shakes everyone off.
- When someone leaves the middle of a stack, the players above slide down instead of falling.
- Riders sit just above the carrier's eyes, so the carrier can still mine, build and fight. Under low ceilings they duck down, and bump off when there's no room.
- Teleports, portals, logging out, dying, spectator mode and sleeping all leave the stack cleanly, and riders are never carried off with a teleporting player.
- `/stack on`, `/stack off` and `/stack toggle` to choose whether others can ride you, and `/stack reload` for operators.
- LuckPerms-friendly permission nodes, a small config file, and support for the Vanish mod.
- Server-side: players connect with a normal vanilla client.
