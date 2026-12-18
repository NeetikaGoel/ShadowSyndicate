# Release roadmap

## Prototype status

The current build is a playable desktop vertical slice with three deterministic operations, a complete movement-to-extraction loop, readable sight lanes, combat, lives, blade durability, pause/restart controls, and local mission unlocks. It is suitable for a guided investor demonstration of the core idea.

It is not yet a public release. Production content, automated gameplay coverage, a packaged installer, broader hardware/input support, and full user settings are still needed.

## Proposed stages

### 1. Stabilize the core

- Add automated coverage for movement boundaries, gold totals, combat outcomes, patrol vision, restart, and extraction.
- Playtest every seeded operation from start to finish and tune the gold quota and enemy placement.
- Add a complete operation result screen with score, turns, damage taken, and replay choices.
- Review keyboard focus, window resizing, and low-resolution layouts on supported Windows machines.

### 2. Build the full game experience

- Commission or create a consistent character, environment, and interface art set.
- Add sound design, music, and optional volume controls.
- Expand operations with authored objectives, environmental alarms, gadgets, and distinct guard behaviors.
- Add difficulty options and accessible controls such as key remapping, color-safe sight indicators, and scalable text.

### 3. Prepare a release build

- Decide supported operating systems and package the JRE and assets in an installer or signed application bundle.
- Add versioning, crash reporting with a privacy review, and a recoverable settings/save format.
- Add save migration and backup behavior before expanding the persisted player profile.
- Document third-party asset and library licenses, privacy behavior, and minimum hardware requirements.

### 4. Validate with players

- Run moderated sessions with players unfamiliar with the rules.
- Measure whether players understand sight lanes, the quota, and the consequences of combat without verbal coaching.
- Use findings to tune operation length, difficulty, tutorial pacing, and the investor demo flow.

## Release acceptance checklist

- All operations are completable and their goals match the displayed quota.
- No two actors spawn on the same tile or overlap a gold cache.
- Patrols do not move through walls, skip tiles, or become stuck at route endpoints.
- A blocked move has no turn cost; a restart cleanly resets all state.
- The game can be built and launched from a clean checkout using documented steps.
- The installer launches without a developer JDK and includes the required assets and licenses.
- User settings and progression behave predictably across upgrades and can be reset by the player.
- Keyboard-only play, readable contrast, and supported display sizes have been reviewed.

## Branch checkpoints in this repository

- `checkpoint/pre-upgrade-2026-12-19` preserves the work that was already present in the workspace.
- `stage/01-neon-command-center` adds the command screen, board renderer, HUD, and field guide.
- `stage/02-reliable-heist-loop` improves patrol turns, seeded operation setup, gold accounting, state copies, and local unlock persistence.
- `stage/03-investor-demo-and-release-docs` contains the current documentation and demo packaging work.

Each branch is committed independently. They form a progression from the checkpoint; none is merged into `main` or pushed to the remote.
