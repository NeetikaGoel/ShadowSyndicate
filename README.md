# Shadow Syndicate: Ledger of Gold

A turn-based stealth heist for the desktop. The guards only move when you do, so every step is a decision: read the flashlights, take the gold, find the torn ledger page and leave without being seen.

![Title screen](docs/images/title.jpg)

| | |
| --- | --- |
| ![Lantern Row](docs/images/lantern-row.jpg) | ![The Observatory](docs/images/observatory.jpg) |
| ![The Regent's Palace](docs/images/palace.jpg) | ![The Grand Vault](docs/images/grand-vault.jpg) |
| ![Customs House](docs/images/customs-house.jpg) | ![The Foundry](docs/images/foundry.jpg) |

## Play

You need JDK 11 or later, with `java` and `javac` on your `PATH`. Nothing else has to be downloaded.

### From a terminal on Windows

Open a terminal in the project folder.

**PowerShell, including the VS Code terminal:**

```powershell
.\build.bat
```

**Command Prompt:**

```cmd
build.bat
```

This compiles the game and starts it. The `.\` matters in PowerShell, which does not run programs from the current folder without it.

### From VS Code

Double-clicking `build.bat` in the VS Code file list only opens it as text. Use one of these instead:

- Press **Ctrl+Shift+B**. The project includes a build task that compiles and starts the game.
- Choose **Terminal > New Terminal**, then type `.\build.bat`.

Double-clicking `build.bat` does work in Windows File Explorer.

### Other tasks

| Command (PowerShell) | What it does |
| --- | --- |
| `.\build.bat` | Compile and play |
| `.\build.bat demo` | Play with all ten heists open, using a separate save |
| `.\build.bat test` | Run the rules and audio tests |
| `.\build.bat uitest` | Open the real window and play through it automatically |
| `.\build.bat jar` | Create `dist\ShadowSyndicate.jar` |
| `.\build.bat exe` | Create a Windows app folder that does not need Java installed (JDK 14 or later) |
| `.\build.bat help` | List the tasks |

The app made by `exe` is not code signed. Windows Smart App Control or SmartScreen may block it, so use the jar or `build.bat` on computers where that happens.

### macOS and Linux

The code has no Windows-only parts, but it has only been tested on Windows.

```sh
mkdir -p out
find src/main/java -name '*.java' > sources.txt
javac --release 11 -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out:lib/*" main.Main
```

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

The in-game field guide explains every rule with a moving picture.

![Field guide](docs/images/field-guide.jpg)

## What is in the game

- **Ten hand-made heists** across five settings, from the Old Quarter to the Grand Vault. Each one introduces or combines ideas.
- **Guards you can read.** Watchmen patrol, sentries turn on a rhythm, captains see further. An arrow shows what each one does next.
- **Machines:** pulsing lasers, sweeping cameras, locked doors, and terminals that shut the network down.
- **The Magpie,** a rival thief who takes gold before you can.
- **Tools:** smoke, lure coins, a shadow dash and a limited rewind.
- **Progress:** stars, ranks, ten ledger pages and six permanent upgrades at the Black Market.
- **Music that reacts.** A tension layer rises when the guards are hunting you.
- **Saves.** Progress is kept automatically, and an unfinished heist can be resumed.

Progress is stored in the `.shadow-syndicate` folder in your home directory. Settings has a button to erase it.

## Project layout

```text
src/main/java/
  audio/      Synthesized effects, music and mixer
  entities/   Guards, player, cameras, lasers
  enums/      Directions, tiles, items, guard types
  game/       Rules, levels, scoring and progress
  gui/        Screens and drawing
  main/       Entry point
  util/       JSON and save files
  world/      Grid, level format, pathfinding
src/test/java/  Rules, audio and window tests
lib/            Gson
docs/           Design, demo and release notes
```

`src/main/java/images` holds artwork from the first prototype. The current game draws everything in code and does not use it.

## More documents

- [Gameplay and architecture](docs/GAMEPLAY_AND_ARCHITECTURE.md): exact rules, code structure and how to add a level
- [Investor demo guide](docs/INVESTOR_DEMO.md): a rehearsed five-minute presentation
- [Release roadmap](docs/RELEASE_ROADMAP.md): what is done and what a public release still needs

## AI assistance disclosure

AI assistance was used for the game code, level design, drawn artwork, synthesized audio and documentation. The team should review the work and this disclosure against the course requirements before submitting or presenting the project.
