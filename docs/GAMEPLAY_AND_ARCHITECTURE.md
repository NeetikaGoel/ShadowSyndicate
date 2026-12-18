# Gameplay and architecture

## Player objective

Each operation unfolds one move at a time across a grid of floor tiles, masonry, gold caches, and an extraction point. The operative starts at the north-west entrance. Recover at least 80% of the level's total gold, then step onto the green exit.

Gold is placed on accessible floor tiles. Rivals carry additional gold that can be recovered through a successful fight. Guards and rivals have a facing direction and a limited, straight sight lane. A wall blocks that lane. Entering an enemy tile starts combat; approaching an enemy already watching the operative causes an ambush. The Shadow Blade loses integrity during successful fights and is destroyed when its durability reaches zero. Losing a life returns the operative to the entrance. A rival who catches the operative takes any carried gold.

The patrol phase follows a successful step or successful combat. A move into a wall or outside the map does not spend a turn. Guard routes move one tile at a time along their lanes so their direction and sight are readable. The three maps use fixed seeds to make a demo repeatable.

## Controls and feedback

- **Arrow keys / W A S D:** move
- **Esc:** open the pause dialog; after a terminal outcome, return to command
- **H:** open the field guide
- **R:** request a restart of the current operation
- **Mouse:** use the mission cards and dialog actions

The left panel tracks recovered gold against the extraction quota and shows the turn count. The right panel shows remaining lives, blade integrity, living threats, and a vision legend. The message bar gives the latest movement, combat, or extraction result. The board uses separate color treatments for guard sight, rival sight, gold, and extraction.

## Architecture

| Area | Responsibility |
| --- | --- |
| `game.GameState` | Current operation, grid, actors, gold totals, lives, and extraction quota |
| `game.GameStateManager` | Validates player actions and applies combat, collection, patrol, and extraction transitions |
| `game.GameInitializer` | Creates a seeded operation, lays out gold, and initializes the player's equipment |
| `game.LevelManager` | Defines each operation's grid size, enemies, and patrol routes |
| `world.Grid` / `entities.Cell` | Row and column lookups plus terrain and gold data |
| `world.MazeGenerator` | Seeded wall placement for repeatable layouts |
| `entities.Guard` | Stepwise patrol movement, direction, vision range, and lane preparation |
| `gui.GameWindow` | Command screen, tactical renderer, HUD, controls, help, and mission progression |
| `util.JsonUtils` | JSON serialization helpers for state snapshots |

`GameStateManager` is the only gameplay component that should apply a player action. The UI asks for an action and then reads the updated `GameState`, so rendering does not own gameplay rules. `GameState`'s copy constructor makes independent copies of the grid and actors for state snapshots.

## Determinism and progression

Each operation uses a fixed seed for its maze and gold layout. The same operation therefore starts with the same terrain, cache positions, and initial threat positions. Mission unlocks are saved through Java's local `Preferences` store. The game does not currently save a position, inventory, or turn history between launches.

## Build and assets

`build.bat` compiles source files into `out`, copies `src/main/java/images` to `out/images`, and launches `main.Main`. The renderer also paints the floor, walls, gold, extraction marker, and actors in Java2D, so it retains a usable visual fallback when an optional sprite is missing. Gson is bundled in `lib/` and no dependency download is required.

## Current scope

The prototype focuses on the readable turn loop and investor demo flow. It does not yet include audio, gamepad input, mid-operation saving, online services, a content editor, accessibility remapping, automated balance telemetry, or a packaged installer. Those are roadmap items rather than shipped capabilities.
