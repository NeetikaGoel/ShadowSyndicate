# Shadow Syndicate: Ledger of Gold

A turn-based stealth heist for the desktop, written in Java. The guards only move when you do, so every step is a decision: read the lantern light, take the gold, find the torn ledger page and leave without being seen.

Ten handcrafted heists, built in plain Java without a game engine. All art is drawn in code and all audio is synthesized at runtime.

![Title screen](docs/images/title.jpg)

![A heist in progress](docs/images/play.gif)

## Quick start

You need JDK 11 or later, with `java` and `javac` on your `PATH`. Nothing else has to be downloaded.

Open a terminal in the project folder and type:

```powershell
.\build.bat
```

This compiles the game and starts it. The command is the same in PowerShell, Command Prompt and the VS Code terminal. Keep the `.\` at the front, because PowerShell does not run files from the current folder without it.

To look around without playing through, use `.\build.bat demo`. It opens all ten heists and keeps its own save.

<details>
<summary>VS Code, other commands, macOS and Linux</summary>

**VS Code.** Double-clicking `build.bat` in the file list only opens it as text. Press **Ctrl+Shift+B** instead, or choose **Terminal > New Terminal** and type `.\build.bat`. Double-clicking does work in Windows File Explorer.

| Command | What it does |
| --- | --- |
| `.\build.bat` | Compile and play |
| `.\build.bat demo` | Play with all ten heists open, using a separate save |
| `.\build.bat test` | Run the rules and audio tests |
| `.\build.bat uitest` | Open the real window and play through it automatically |
| `.\build.bat jar` | Create `dist\ShadowSyndicate.jar` |
| `.\build.bat exe` | Create a Windows app folder that does not need Java installed (JDK 14 or later) |
| `.\build.bat help` | List the tasks |

The app made by `exe` is not code signed. Windows Smart App Control or SmartScreen may block it, so use the jar or `build.bat` on computers where that happens.

**macOS and Linux.** The code has no Windows-only parts, but it has only been tested on Windows.

```sh
mkdir -p out
find src/main/java -name '*.java' > sources.txt
javac --release 11 -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out:lib/*" main.Main
```

</details>

## Features

### Gameplay

- **Ten handcrafted heists** across five settings: street, foundry, mansion, museum and vault. Each heist introduces new mechanics and combines earlier ones.
- **Deterministic turn-based stealth.** The world advances only when the player acts, so every situation can be read and planned.
- **Three objectives per heist:** escape with the quota, recover the ledger page, and remain undetected. Results are ranked from C to S against a par turn count.
- **Optional dares.** Each heist carries one of five challenges, such as collecting every coin or finishing without rewinding, with a gold reward.
- **Player tools:** smoke bombs, lure coins, a two-tile dash, a limited rewind and a preview of next turn's guard coverage.

### Enemy behavior

- **Three guard types** with distinct roles: watchmen patrol fixed routes, sentries rotate on a schedule, and captains see further and are harder to take down.
- **Pursuit and search.** A guard who loses sight of the player follows the player's last heading, then searches before returning to patrol. Searching guards check deeper into shadows.
- **Coordinated alarms.** When an alarm is raised, responding guards split up: one moves to the player's last position while another covers the exit or cuts ahead.
- **Memory.** Captains notice gold that has gone missing from their route and investigate, and they are fooled by a lure only once.
- **A rival thief.** The Magpie competes for the same gold in heists 5, 7, 9 and 10 and flees from the player when carrying loot.
- **Readable intent.** Guards announce what they are doing in speech bubbles, and an arrow shows each guard's next move.

| | |
| --- | --- |
| ![Spotted by a watchman](docs/images/spotted.jpg) | ![The Observatory](docs/images/observatory.jpg) |
| ![The Regent's Palace](docs/images/palace.jpg) | ![The Grand Vault](docs/images/grand-vault.jpg) |

### Campaign and progression

- **City map campaign.** Ten landmarks across an animated city. Each heist has a case file with a live simulation of the level, the guards on duty, its heat rating and its dare.
- **Mechanic briefings.** Every new tool, enemy or rule is introduced before the heist with a self-running demonstration.
- **Black Market.** Six permanent upgrades, each demonstrated in animation before purchase.
- **Autosave and resume** for both progress and unfinished heists.

![City map and case file](docs/images/city-map.jpg)

| | |
| --- | --- |
| ![Briefing](docs/images/briefing.gif) | ![Black Market](docs/images/market.gif) |

### Presentation

- **All art is procedural.** Characters, buildings, lighting and animation are drawn with Java2D at runtime. The game ships with no image files.
- **Synthesized, adaptive audio.** Sound effects and music are generated in code, and a tension layer rises while the player is being hunted.
- **Field guide** with an animated example for every rule.

## How to play

1. **Steal 80% of the gold** on the map. The exit opens as soon as you have it.
2. **Stay out of the light.** Red tiles get you caught. On amber tiles you are spotted and chased.
3. **Reach the exit.** Escaping earns one star, the ledger page a second, and never being seen a third.

| Input | Action |
| --- | --- |
| Arrow keys or **W A S D** | Move one tile. Hold to keep walking; you stop before danger |
| Mouse click | Walk to a tile, avoiding watched tiles when there is a way around |
| **Space** | Wait one turn |
| **1** | Drop a smoke bomb |
| **2**, then a direction | Throw a lure coin |
| **3**, then a direction | Dash two tiles |
| **Z** or **Backspace** | Rewind one turn |
| **Tab** (hold) | See which tiles will be watched next turn |
| **H** or **F1** | Field guide |
| **R** | Restart the heist |
| **Esc** or **P** | Pause, settings, save and leave |
| **F11** | Full screen |

Progress is stored in the `.shadow-syndicate` folder in your home directory. Settings has a button to erase it.

## Technical highlights

About 10,600 lines of Java 11 with one library (Gson, for save files). It uses no game engine, image files or sound files.

| Idea | How it works |
| --- | --- |
| **Rules know nothing about the screen** | `GameStateManager` is the only class that changes a heist. Each action returns a list of events, and the screen turns them into motion, sound and speech |
| **The lights never lie** | One class decides what can be seen. The rules and the colored tiles both ask it, so the board always shows the truth |
| **Deterministic turns** | The same moves always give the same result. That makes rewind, the next-turn preview and automated testing simple |
| **Every level is checked for fairness** | A search bot finishes all ten heists unseen and within par, with no gadgets and no takedowns. It also wins all ten dares unseen |
| **Smooth without a GPU engine** | Still art is cached at screen resolution, and detailed animations are painted on background threads. A heist frame takes about 8 to 12 ms on the development laptop |

```text
src/main/java/
  audio/      Synthesized effects, music and mixer
  entities/   Guards, player, rival, cameras, lasers
  enums/      Directions, tiles, items, guard types, features
  game/       Rules, levels, dares, scoring and progress
  gui/        Screens, animation and drawing
  main/       Entry point
  util/       JSON and save files
  world/      Grid, level format, pathfinding
src/test/java/  Rules, audio and window tests, and the search bot
lib/            Gson
docs/           Design, demo and release notes
```

`src/main/java/images` holds artwork from the first prototype. The current game does not use it.

More detail:

- [Gameplay and architecture](docs/GAMEPLAY_AND_ARCHITECTURE.md): exact rules, code structure and how to add a level
- [Demo guide](docs/INVESTOR_DEMO.md): a five-minute walkthrough for showing the game to someone
- [Release roadmap](docs/RELEASE_ROADMAP.md): what is done and what a public release still needs

## Status

The game is complete and playable from the title screen to the ending. It has been checked by automated tests and scripted play, not yet by a group of outside players, and only on Windows.

## About

Shadow Syndicate is a personal project by Neetika Goel. It started in January 2026 as a Java prototype focused on game state management, with a grid, guards, gold collection and JSON saves, and grew into a complete game.

My role covered the concept and the design direction: the campaign structure, the mechanics and enemy behavior, the progression systems and the visual style, along with playtesting and iterating on each development stage. Development was assisted by AI coding tools.
