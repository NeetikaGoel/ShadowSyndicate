# Investor demo guide

## One sentence

**Shadow Syndicate is a stealth heist where every move changes the patrol map, and the player trades risk for a clean extraction.**

## The 3 minute walkthrough

### 1. Set the premise (20 seconds)

From the command screen, introduce the operative's goal: enter a guarded district, recover the ledger's gold, and escape. Point out the three operation cards and the persistent unlock path.

### 2. Show the tactical language (40 seconds)

Deploy **The Old Quarter**. Identify the operative, gold cache, exit marker, and the amber/red vision lanes. Explain that walls cut off sight and that the enemies only take their patrol phase after the player's action.

### 3. Play the risk/reward loop (90 seconds)

Use the arrow keys or **W A S D** to move. Collect a cache and point to the gold quota moving in the left panel. Let a guard advance once so the audience can see its one-tile movement and changing sight direction. Use the field guide (**H**) to summarize the combat, lives, and blade rules. The board is deterministic, so this sequence can be rehearsed.

### 4. Close on extraction and progression (30 seconds)

Show the exit quota, the pause/restart controls, and the next operation card. Describe the current build as a playable vertical slice and use the release roadmap to frame the next investment: production art, more authored maps, audio, persistent mission saves, broader input support, and packaging.

## Suggested narration

> "This is a stealth game where the map reacts to each decision. You can take a safer route for the quota, or cut through a sight lane and risk a fight. The current prototype proves the core loop: readable patrols, clear stakes, recovery of gold, and extraction. The three operations give us a repeatable path for expanding content and difficulty."

## Demo preparation

- Build from the repository root with `build.bat` before the meeting.
- Keep the game at a comfortable window size; the tactical board scales with the available space.
- Start with **The Old Quarter**. Its small map is easier to explain and its seeded layout is repeatable.
- Use the field guide if the audience wants the full rules; return to the board with its button.
- Keep [the release roadmap](RELEASE_ROADMAP.md) available for questions about scope and next steps.

## What this prototype demonstrates

- A distinct visual identity for mission selection and the tactical board
- A clear risk/reward loop with patrol sight, combat, gold quota, and extraction
- Predictable, deterministic operations suitable for a live walkthrough
- A small but extensible Java model with explicit state transitions

## Claims to keep precise

This is an offline, single-player desktop prototype. It does not include online play, a mid-operation save, audio, gamepad input, a content editor, or a production installer. Mission unlocks persist locally on the current computer account. Use the roadmap to distinguish the working prototype from planned production features.
