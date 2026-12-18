# Shadow Syndicate: Ledger of Gold

**A tactical stealth heist prototype built in Java Swing.** Read the patrols, recover enough gold, and reach extraction before the security net closes.

This repository contains a playable desktop prototype with three operations, a tactical grid, directional enemy sight, combat, mission progression, and a cinematic command screen. It is designed to be easy to build and demonstrate from a clean checkout.

## Play the prototype

### Requirements

- JDK 11 or later (`java` and `javac` on `PATH`)
- The bundled Gson dependency at `lib/gson-2.10.1.jar`
- Windows for the one-click launcher; other platforms can use the manual commands below

### Windows quick start

Double click `build.bat` from the project folder. It compiles the Java sources, copies the artwork into the output folder, and launches the game.

### Manual build and launch

Run these commands from the repository root on Windows:

```cmd
if not exist out mkdir out
javac -encoding UTF-8 -cp ".;lib/*" -d out src\main\java\entities\*.java src\main\java\enums\*.java src\main\java\game\*.java src\main\java\util\*.java src\main\java\world\*.java src\main\java\main\*.java src\main\java\gui\*.java
xcopy /E /I /Y src\main\java\images out\images
java -cp "out;lib/*" main.Main
```

On macOS or Linux, replace the classpath separator `;` with `:` and use the corresponding path separators. For example, `-cp ".:lib/*"`.

## Controls

| Input | Action |
| --- | --- |
| Arrow keys or **W A S D** | Move one tile |
| **Esc** | Pause; after the mission ends, return to command |
| **H** | Open the field guide |
| **R** | Restart the current operation after confirmation |
| Mouse | Select an operation or use the on-screen controls |

Each successful step or combat action advances the guards; blocked movement has no turn cost. Red tiles show guard sight; amber tiles show rival sight. Walls block sight. Collect at least **80% of the available gold** and reach the green exit to complete an operation. Successful missions unlock the next operation. Unlocks persist in the local Java Preferences for the current computer account; a mission in progress is not saved.

## What is in the prototype

- A cinematic mission select and a detailed, resize-aware tactical board
- Three deterministic operations with different grid sizes and threat patterns
- Stepwise guard routes, directional sight lanes, and wall occlusion
- Gold collection, rival-held gold, combat, lives, blade durability, and extraction
- Pause, restart, abort confirmation, keyboard help, and persistent operation unlocks
- A centralized `GameState` and `GameStateManager` for predictable state changes

See [Gameplay and architecture](docs/GAMEPLAY_AND_ARCHITECTURE.md) for the rules and code map, [Investor demo guide](docs/INVESTOR_DEMO.md) for a short presentation flow, and [Release roadmap](docs/RELEASE_ROADMAP.md) for the next work required before a public release.

## Project layout

```text
src/main/java/
  entities/   Player, Cell, Guard, Thief, Weapon
  enums/      Directions, cell types, actions
  game/       Configuration, initialization, state and rules
  gui/        Swing command center and tactical board
  images/     Game artwork
  main/       Desktop entry point
  util/       JSON and validation helpers
  world/      Grid, level data and maze generation
lib/          Bundled Gson dependency
docs/         Gameplay, demo and release notes
out/          Compiled output used by the Windows launcher
```

## Prototype boundaries

This is an investor-demo prototype, not a finished commercial release. It is a single-player desktop build with no mid-operation save, audio, gamepad support, online features, or installer. Mission unlocks are local to the computer account. The current artwork is a mix of supplied sprites and custom-painted grid detail.

## AI assistance disclosure

AI assistance was used to refine the interface, gameplay code, and project documentation. The team should review the rules, balance, and disclosure against the course requirements before submitting or presenting the project.
