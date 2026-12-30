# Changelog

## Unreleased

### Fixed
- **Switching items no longer cuts a vein short.** The vein keeps using the tool that started it, also when a tool-switching mod such as AutoTools puts your last item back in your hand. It still stops if the tool leaves your inventory.

## 2.3.24 — 2026-12-22

### Added
- **A hint if you forget to sneak.** Mine an ore vein without holding Sneak and the action bar tells you which key to hold. It shows a few times at most, never after you have veined, and Messages off turns it off.

### Fixed
- **Tall trees and long veins come out whole.** A vein stopped 16 blocks from the block you broke, so the top of a big spruce stayed. It now reaches 32 blocks; your max blocks setting still decides how many.

## 2.3.22 — 2026-12-14

### Added
- **Minecraft 26.4** on Fabric, Quilt, NeoForge and Forge.

### Fixed
- **No more light flash when a vein starts.** The ores around the first one lit up for about half a second, then went back. Now they keep their shade and pick up the light smoothly as they fly out.
- **The stone behind the block you mine lightens smoothly too**, instead of jumping bright. Also with Sodium, Iris and shader packs.
- Ores near lava or lamps no longer light up as if the light were right next to them.

## 2.3.13 — 2026-12-05

### Fixed
- **Messages off now also silences the add-on note** ("Your pickaxe needs the Veinminer enchantment") that Enchanted Veinminer shows when you sneak-mine with an unenchanted pickaxe.
- **That note is readable again on 1.21.1**, where it showed as a long line of code.

## 2.3.11 — 2026-12-05

### Fixed
- **Tools that mine the block their own way now start a vein**, for example the paxel and other tools from Just Dire Things on NeoForge. Claimed or protected blocks are still left alone.

## 2.3.10 — 2026-12-03

### Changed
- No more report pop-up after a crash. Bugs are reported with the Report bug button in the settings.

## 2.3.9 — 2026-12-03

### Changed
- **Blocks in the chain look like the real block.** A block waiting for its turn is the real block itself, and the moment it starts moving it keeps the same colour, light and shading, then picks up the light around it as it flies. On every supported Minecraft version, plain and with shaders.
- **Minecraft 1.20.1 has the small swirl puffs of newer versions** when blocks pop, instead of the large smoke puffs. Players without the mod on a server still see the old puff.

### Fixed
- **No more colour change with a shader pack on Minecraft 26.1.2, 1.21.11, 1.21.1 and 1.20.1** (tested with Complementary).
- No black faces or stray shadows on blocks that pop out of a vein.
- Glowing ores keep their glow while popping on Minecraft 1.21.1 with shaders.

## 2.2.2 — 2026-12-02

### Fixed
- **Pickaxes from other mods now start a vein on Minecraft 1.20.1.** Any tool that mines stone faster than a bare hand counts as a pickaxe, so modded pickaxes (copper tools, for example) work without any setup.

### Added
- **Your tools:** list a tool from any mod (or an item tag) that should start a vein, in the settings screen ("Your tools") or with `/veinminer tool add` and `/veinminer tool remove`; saved as `custom_tools` in `config/veinminer.json`. A listed item still has to be able to mine the block, so a stick or an apple does nothing.

## 2.2.1 — 2026-11-30

### Fixed
- **Blocks keep their colour when the chain picks them up** on Minecraft 26.1.2, 1.21.11, 1.21.1 and 1.20.1. With a shader pack on, these versions still show the colour change.
- **A vein stopped by an add-on now tells you why.** With Enchanted Veinminer, for example, the action bar says what your tool needs instead of nothing happening. ([#14](https://github.com/ProfetGit/veinminer/issues/14))
- **Opening the block picker no longer crashes** when a modded block fails to report its hardness, as seen with Dynamic Trees installed. ([#8](https://github.com/ProfetGit/veinminer/issues/8))

## 2.2.0 — 2026-11-27

### Changed
- **New settings screen**, shared by all Profet mods: every Veinminer option has a live preview that shows what it does (the vein popping, how many blocks, corners, tool wear, where the loot lands, the message), Quick setup presets, search, reset per option and an in-game bug report button. Same options, same `config/veinminer.json`. Open it from Mod Menu, the mod list's Config button, or the golem button in the pause menu. On every supported Minecraft version and loader.
- On a server the options are locked: the server's own settings apply (operators change them with `/veinminer set`).

### Fixed
- **"Loot lands: At your feet" now works with the chain animation off.** The loot of a vein that breaks all at once moves to you, the same setting as with the chain on.
- **Minecraft 1.21.11 Forge no longer logs "Couldn't load mod:veinminer pack metadata".**

## 2.1.6 — 2026-11-26

### Fixed
- **Minecraft 1.21.11 Forge no longer logs "Couldn't load mod:veinminer pack metadata".** The 1.21.11 Forge file declared a pack format the game rejects. Other versions and loaders are unchanged.

## 2.1.5 — 2026-11-24

### Added
- **Minecraft 1.21.11 support** on Fabric, Quilt, NeoForge and Forge. Same vein mining, chain animation, settings screen and custom blocks as the other versions. (Like 1.21.1 and 1.20.1, the glowing-ore shader fix from 2.1.5 is a 26.2+ client feature and does not apply here.)

### Fixed
- **Glowing ores no longer dim when they turn into the chain animation.** With a shader pack that makes ores glow (Complementary's "Glowing Ores"), the yellow glow of gold ore (and other glowing ores) turned dull and olive on the side and lower faces for the moment the ore was animating. The animated ore now keeps exactly the glow of the real block. Measured with Complementary on gold ore: the glow brightness matches the real block on every face (within 2 %).

## 2.1.4 — 2026-11-23

### Fixed
- **A block that turns into the chain animation now looks exactly like the block it replaced.** Before, the animated block could look lighter or washed out next to real blocks, with and without a shader pack, and ores lost their face shading. On 26.2 and 26.3 with the mod on your side, the animated block is now drawn the way the game draws the real block (same light, shading and shader-pack look, ore glow kept). Measured with Complementary: within 0.3 % of the real block's brightness.

## 2.1.3 — 2026-11-23

### Fixed
- **Ores keep their shader glow while the chain runs.** With a shader pack that makes ores glow (Complementary's "Glowing Ores"), an ore used to go dark the moment it turned into the chain animation. Ore stand-ins now show as the ore's own item, which the shader treats as the ore, so the glow stays. Without a shader pack the ore sides can look a touch different in shade while the chain runs.

## 2.1.2 — 2026-11-23

### Added
- **Minecraft 26.1.2** on Fabric, NeoForge and Forge. The chain, settings screen, block picker and server features are the same as on 26.2. The 26.2+ client-only render fixes (shading and light of the chain stand-ins, break particles) are not on 26.1.2.

## 2.1.1 — 2026-11-22

### Fixed
- **No more colour change when a block turns into the chain animation.** The block that squashes and vanishes now keeps the light of the block it replaced, and it no longer brightens or darkens as the vein opens up. On 26.2 and 26.3 with the mod installed on your side, it also gets the same face shading as a placed block (the sides and underside used to look slightly darker).
- **No more black blocks, loot and particles deep in a vein.** Ores buried behind other ores, the flying loot, and the break particles used to come out black, because the light inside the rock is zero. They now show at least the light of the face you opened. On 26.2 and 26.3 the particles need the mod on your side too.

## 2.1.0 — 2026-11-12

### Added
- **Settings screen.** All settings in one menu, no file editing: on Fabric through Mod Menu's configure button (Mod Menu is optional), on NeoForge and Forge through the mod list's Config button. It edits your single-player settings, which apply right away in your world and on a LAN world you host. On a server, its operators still use `/veinminer set`.
- **Dirt, sand, gravel and clay.** Sneak and dig with any shovel, modded ones too, and the whole patch comes out in the same chain. Dirt includes grass, podzol and mycelium. These four are off by default: turn them on in the settings screen or with `/veinminer set groups.dirt true`. A pickaxe never veins them, and suspicious sand and gravel are left alone.
- **Your own blocks.** Add any block, or a whole block tag such as `#minecraft:logs`, to your own list, and it veins too. Use the settings screen's "Add or remove blocks..." (search every block, modded ones included, or "Add the block I'm looking at"), or, for operators on a server, `/veinminer add` and `/veinminer remove`. Each entry veins with the right tool for it; blocks no tool is made for, like glass, vein with anything. Your list wins over the built-in switches, but blocks that hold items (chests and the like) never vein.
- Sand and gravel stay put while the chain runs, so they don't fall away before their turn. If the chain stops early, what's left falls as normal.
- **Data groups** take `"tool": "correct"` (any tool that is right for the block, such as a shovel or an axe) and `"default": false` (the group starts off).

### Changed
- "Pickaxe is too worn" now says "Tool is too worn".
- `/veinminer status` lists the groups that are off.

### Not yet tested
- "Add the block I'm looking at" and adding a `#tag` through the block picker (both work as commands and in the self-test).
- The Mod Menu and Config buttons pressed by hand anywhere but Fabric 26.3 (the screen itself passes its self-test on every loader).
- Your own blocks in multiplayer.
- On 1.21.1 and 1.20.1 the settings screen has no section headings and no notice when you open it on a server; on 1.20.1 your own blocks sit between Clay and the ores.

## 2.0.0 — 2026-11-05

Veinminer is now a mod. It replaces the data pack and keeps the same chain: the vein pops block by block from the ore you mined, faster and faster, and the loot flies in an arc to land at your feet. It runs on Minecraft **26.3, 26.2, 1.21.1 and 1.20.1**, with **Fabric** (needs Fabric API), **Quilt**, **NeoForge** and **Forge**. On 1.20.1 one jar serves Forge and NeoForge.

### Added
- **Any ore from any mod.** A block in `#c:ores/<name>` is a vein of that name (tin, zinc, lead, and so on). Ores without a subtag get a group of their own. Modded ores break exactly as if you mined each one yourself: their own drops, XP and events.
- **Data groups.** A data pack can add a group or move an ore into another one (`data/<namespace>/veinminer/group/<name>.json`), and `#veinminer:never` takes blocks out of every group. Ores with a block entity are never mined by a vein.
- **Claims and protections.** Every block's break is offered to the server's break events with your player, so claim mods refuse block by block. A vein across a claim border breaks only the allowed part. Fake players (machines, turtles) never start a vein.
- **Fair by construction.** Loot, XP and tool wear equal mining every block by hand with the same pickaxe, Fortune and Silk Touch included. A vein never breaks your pickaxe: it stops before the last point of durability.
- **Crash safety.** Nothing in the world changes until a block's turn, so a crash, a stopped server or a chunk unload leaves the rest of the vein as ore.
- **`/veinminer`** turns veining off or on for you (saved), `/veinminer status` shows the settings and the groups, and operators get `/veinminer set <key> <value>` and `/veinminer reload`.
- **Config file** `config/veinminer.json`, re-read while the game runs: `max_blocks`, `require_sneak`, `drops`, `durability`, `diagonal`, `animation`, `feedback`, `visit_cap` and a switch per group.
- **Java hooks** `VeinminerEvents` for mods; the data pack hooks `#veinminer:api/cancel` and `#veinminer:api/loaded` keep working (checked with a stand-in add-on; Enchanted Veinminer itself is not yet re-tested on 2.0). On 1.20.1 the function-tag cancel hook cannot run, the Java hook can.
- **Conflict warning** when FTB Ultimine, Liteminer, OreVein or Ore Excavation are installed too.
- **Lag guard:** while the server is overloaded, veins are halved until it recovers.
- **Cheap.** Starting a vein of 64 takes under a millisecond on the server, and a whole chain costs about 14 ms of server time (1.3.3: about 180).

### Changed
- The animation runs from the mod instead of command functions: the same timings, sounds, arcs and landing spots as 1.3.3. The chain's XP now arrives as one lot of orbs at the landing spot, and the loot of the block you mined joins the chain instead of waiting in the hole.
- Settings moved from the scoreboard menu to `config/veinminer.json`.

### Notes for 1.3.x users
- Remove the 1.3.x data pack or jar when you add 2.0. Don't run both.
- The first time a 1.3.x world loads, Veinminer imports your settings and each player's on/off choice, turns the old data pack off, and tells the operators once.
- Creative and adventure mode never start a vein, as before.
- The 1.3.x data pack zip and server plugin stay on 1.3.3 and get no more updates.
