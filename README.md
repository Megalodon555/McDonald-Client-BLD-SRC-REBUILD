![ClickGUI](clickgui.jpg)

# McDonalds Client 1.1.7 (Rebuild)

A rebuilt version of the **McDonalds Client** — a Minecraft **1.12.2** Forge PvP cheat client focused on anarchy/crystal PvP.

- **Minecraft version:** 1.12.2
- **Forge version:** 1.12.2-14.23.5.2864
- **Mod version:** 1.1.7
- **Original authors:** zPrestige_, TaterOnTop, Peterrr__, Perry
- **Rebuild by:** Keplerqq

> This is a fan rebuild of an old, discontinued client, provided for educational/archival purposes. Using cheat clients on servers may violate their rules — use at your own risk.

## Controls

| Action | Default |
| --- | --- |
| Open ClickGUI | **`O`** |
| Close ClickGUI | `O` again, or `Esc` |
| Chat command prefix | **`:`** |

### ClickGUI

Press **`O`** in-game to open the ClickGUI (`ClickGui` module, bind `24` = `O`). Click a category panel to expand it, click a module to toggle it, and use the middle mouse button / bind button to (re)bind modules. The GUI bind can be changed like any other module bind.

### Chat prefix

Commands are typed in chat with the **`:`** prefix, e.g.:

```
:help
:bind AutoCrystal R
:toggle Speed
```

The default prefix is `:`. You can change it in the ClickGUI settings of the `Clickgui` module (`Prefix` setting), or in chat:

```
:prefix !
```

## Commands

| Command | Usage | Description |
| --- | --- | --- |
| `help` | `:help` | Lists all commands. |
| `bind` | `:bind <module> <bind>` | Binds a module to a key. |
| `module` | `:module <module> <set/reset> <setting> <value>` | Views/changes module settings from chat. |
| `prefix` | `:prefix <char>` | Changes the chat command prefix. |
| `config` | `:config <save/load>` | Saves or loads your config. |
| `friend` | `:friend <add/del/name/clear> <name>` | Manages the friend list (friends are not targeted). |
| `reload` | `:reload` | Reloads the client without restarting the game. |
| `sound` | `:sound` | Toggles/plays the reload sound. |
| `unload` | `:unload` | Unloads the client (type `<prefix>reload` afterwards to reload it). |

## Modules

The client comes with 70 modules across 6 categories.

### Client

| Module | Description |
| --- | --- |
| Clickgui | Opens the ClickGUI; also holds GUI colors, rainbow mode, FOV and the chat prefix setting. |
| CustomFont | Custom font for all client text (use the font command to select one). |
| HUD | HUD elements rendered on your screen (arraylist, watermark, info, etc.). |

### Combat

| Module | Description |
| --- | --- |
| AntiTrap | Places a crystal to prevent you from getting trapped. |
| AutoArmor | Equips the best armor for you automatically. |
| AutoCrystal | Automatically places and breaks crystals. |
| AutoSelfAnvil | Drops an anvil on yourself (self-protection). |
| AutoTrap | Traps other players in a box. |
| AutoWeb | Traps other players in cobwebs. |
| Criticals | Scores critical hits for you. |
| HoleFiller | Fills holes around you. |
| HoleFiller2 | Second variant of HoleFiller. |
| InfiniteRangeCA | Extended-range AutoCrystal variant. |
| Killaura | Attacks nearby players automatically. |
| OffhandCrystal | Switches/manages what is in your offhand (crystals, totems, etc.). |
| SelfFill | Fills the hole you are standing in. |
| Selftrap | Traps yourself in a defensive box. |
| Surround | Surrounds you with obsidian/blocks. |

### Misc

| Module | Description |
| --- | --- |
| Advertise | Advertises McDonalds Client in chat. |
| AutoGG | Sends a message after you kill someone. |
| AutoRespawn | Automatically respawns you after death. |
| BetterPortals | Tweaks portal rendering/behavior. |
| BuildHeight | Allows placing blocks at/above the normal build height limit. |
| BuildHeight | Second variant of BuildHeight (BuildHeight2). |
| ChatSuffix | Modifies your chat messages (adds a suffix). |
| Duel | Tracks players in 1v1/duel situations. |
| ExtraTab | Extends the player list (Tab) overlay. |
| MCF | Middle-click friends: add players to the friend list with middle click. |
| NoHandshake | Does not send your mod list to the server. |
| NoHitBox | Disables/reduces entity hitboxes. |
| PearlNotify | Notifies you when a pearl is thrown. |
| PopCounter | Counts other players' totem pops. |
| ShulkerViewer | Peek into shulker boxes from tooltips. |

### Movement

| Module | Description |
| --- | --- |
| Anchor | Disables movement over holes (keeps you out of holes). |
| Flight | Fly. |
| NoSlowDown | Prevents you from being slowed down (eating, blocking, webs, etc.). |
| NoVoid | Keeps you from falling into the void. |
| PacketFly | Fly using packets. |
| ReverseStep | Step down blocks quickly. |
| Speed | Increases movement speed. |
| Sprint | Modifies/toggles sprinting. |
| Step | Step up blocks without jumping. |
| Velocity | Controls knockback velocity taken. |

### Player

| Module | Description |
| --- | --- |
| Blink | Blinks (delays packets/movement). |
| Burrow | Burrows/teleports you into a block. |
| FakePlayer | Spawns a fake player for testing. |
| FastBow | Instantly charges the bow. |
| FastExp | Fast placing/using items (fast EXP, fast placement). |
| Freecam | Look around freely with a detached camera. |
| Hotbar Refill | Refills your hotbar from your inventory. |
| LiquidInteract | Interact with liquids (place/use while in liquids). |
| MCP | Throws a pearl for you (pearl throw helper). |
| MultiTask | Allows you to eat while mining / use items while mining. |
| Quiver | Rotates and shoots yourself with potion effects. |
| Speedmine | Speeds up mining. |
| TpsSync | Syncs your client with the server TPS. |
| XCarry | Uses the crafting inventory slots as extra storage. |

### Render

| Module | Description |
| --- | --- |
| ArrowESP | Arrow tracers pointing to players. |
| BlockHighlight | Highlights the block you are looking at. |
| ESP | Renders a box ESP around players/entities. |
| Fullbright | Permanent full brightness. |
| HandChams | Changes the color of your hand. |
| HoleESP | Shows safe holes/spots. |
| NoRender | Stops rendering selected things (fire, overlays, etc.). |
| Skeleton | Draws a skeleton inside players. |
| SmallShield | Makes the offhand/shield lower/smaller. |
| Swing | Changes the swing animation (shown as `06dModule` in the GUI). |
| Trajectories | Draws projectile trajectories. |
| Viewmodel | Changes the first-person viewmodel (position/scale). |
| Wireframe | Draws a wireframe ESP around other players. |

## Installation

1. Install **Minecraft 1.12.2** with **Forge 1.12.2-14.23.5.2864**.
2. Drop `McDonalds-Client-1.1.7.jar` into your `mods` folder.
3. Launch the game, press **`O`** to open the ClickGUI, and use **`:`** in chat for commands.

## Building from source

The rebuildable project lives in the `forge/` folder:

```bat
cd forge
gradlew build
```

The built mod jar will be created at `forge/build/libs/McDonalds-Client-1.1.7.jar` (assets, `mcmod.info`, logo and mixins are packaged from `forge/src/main/resources/`).

## Credits

- **Original McDonalds Client (1.1.7):** zPrestige_, TaterOnTop, Peterrr__, Perry
- **Rebuild:** Keplerqq
- The folders at the repository root (`me/`, `club/`, `org/`) contain the original decompiled sources kept for reference; the actual buildable rebuild is in `forge/`.
