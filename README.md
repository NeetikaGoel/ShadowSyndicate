# Shadow Syndicate: Ledger of Gold

A turn-based stealth heist for the desktop, written in Java. The guards only move when you do, so every step is a decision: read the lantern light, take the gold, find the torn ledger page and leave without being seen.

Ten heists, one rival thief, no game engine. Every picture is drawn in code and every sound is synthesized while the game runs.

![Title screen](docs/images/title.jpg)

![A heist in progress: slipping between three patrols](docs/images/play.gif)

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

## The game

### A city worth robbing

Ten landmarks across a living night city. Each has a case file with live footage of the building, the cast on duty tonight and a personal dare from the Magpie.

![City map and case file](docs/images/city-map.jpg)

### New ideas arrive with a show

Every new tool, danger and trick acts itself out before the heist that introduces it.

![Briefing for the Customs House](docs/images/briefing.gif)

### A shop that sells itself

The Magpie keeps the Black Market. Every upgrade demonstrates what it does on its own little stage, without a click.

![The Black Market](docs/images/market.gif)

### Guards that think, and say so

- A guard who loses you follows the way you were heading.
- When an alarm rings, guards split up. Once the exit is open, one may go to cover it.
- Searching guards look deeper into the shadows than calm ones.
- Captains notice missing gold, and fall for a lure coin only once.
- The Magpie, a rival thief, races you for the gold in heists 5, 7, 9 and 10, and runs when you get close.

| | |
| --- | --- |
| ![Spotted by a watchman](docs/images/spotted.jpg) | ![The Observatory](docs/images/observatory.jpg) |
| ![The Regent's Palace](docs/images/palace.jpg) | ![The Grand Vault](docs/images/grand-vault.jpg) |

### And the rest

- **Tools:** smoke bombs, lure coins, a shadow dash and a limited rewind.
- **Machines:** pulsing tripwires, sweeping cameras, locked doors, and terminals that shut the network down.
- **Reasons to return:** three stars, a rank and a dare for every heist, and six permanent upgrades.
- **Music that reacts.** A tension layer rises while you are being hunted.
- **Saves.** Progress is kept automatically, and an unfinished heist can be resumed.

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

## Under the hood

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

## About this project, and how AI was used

Shadow Syndicate is a personal project by Neetika Goel. It began in January 2026 as a small Java prototype about managing game state: a grid, guards, gold and JSON saves. In December 2026 it was rebuilt into the game you see here.

That rebuild was done with AI coding assistants, and this section says so plainly:

- **What AI did.** Most of the current code, level layouts, drawing code, synthesized audio, tests and documentation was written by Anthropic's Claude Code, working from my direction. OpenAI's Codex was used for an earlier iteration, which has since been replaced.
- **What I did.** I created the original concept and prototype, decided what the game should become, set the goals for each stage, played the builds, and sent back what was not good enough.
- **What is not in it.** The game uses no AI-generated image, music or voice files. Its art and sound are produced by code in this repository, which you can read and run.

The commit history shows the work stage by stage, and commits made with Claude carry a co-author line.
