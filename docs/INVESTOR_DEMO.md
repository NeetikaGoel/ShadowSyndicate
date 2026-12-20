# Demo guide

For anyone presenting the game, to an investor, at an interview or to a friend.

## One sentence

**Shadow Syndicate is a stealth game where the guards only move when you do, so every step is a puzzle you can read.**

## Before the meeting

1. Open a terminal in the project folder and run `.\build.bat demo`. All ten heists are open, and the demo keeps its own save, so it never touches your real progress.
2. Press **F11** for full screen and check the sound. Volume is under **Settings**.
3. Play the route below twice. The same moves always give the same result.
4. Run `.\build.bat jar` as a backup. `dist\ShadowSyndicate.jar` starts without compiling.

Do not plan on the `.exe` unless you have tested it on the presenting computer. It is not code signed, and Windows may block it.

## The five-minute walkthrough

### 1. The hook (30 seconds)

Stay on the title screen for a moment, then open the city map and let the case file play.

> "The Regent stole the city's savings and hid the proof in a ledger torn into ten pages. You are the thief who is going to steal it back."

### 2. The core idea (90 seconds)

Start **The Old Quarter**. The briefing introduces the watchman and the takedown by acting them out. Press **Enter** to begin. Take the first three steps of the route below, then stop.

> "Nothing moves until I do. Red tiles mean I am caught. Amber means I am spotted and chased. That arrow shows what the guard does next."

Hold **Tab** to show next turn's danger. Then carry on with the route, which earns three stars and rank S in 48 turns. Use single key presses:

| Part | Keys |
| --- | --- |
| First | → → → ↓ ↓ ↓ → ↓ → → ↑ ↑ → ↓ → ↓ ↓ |
| Then | → → → ↓ → ↑ ← ← ↑ ↑ ↓ ↓ ← ← |
| Last | ↑ ↑ ↑ ↑ ↑ → → → → → ↓ ↓ → ↓ ↓ ↓ ↓ |

If you make a mistake, press **Z** to rewind. That is worth showing anyway.

![Results screen](images/results.jpg)

### 3. Getting caught (45 seconds)

Choose **Play again** and walk into a red tile on purpose. The spotlight closes, you lose a life, and you keep the gold you stole.

> "Failure is quick and funny. It costs a life, not your progress."

![Caught](images/caught.jpg)

### 4. Depth (90 seconds)

Open the city map and select **The Observatory**. The photo in the case file is the real level, running live.

![City map](images/city-map.jpg)

> "Six levels later it is the same rule with more to read: cameras, locked doors, and a terminal that switches the whole network off."

Start it. Press **1** to drop smoke, or throw a lure coin with **2** and a direction. Then show **The Grand Vault** on the map.

![The Grand Vault](images/grand-vault.jpg)

### 5. Why players return (45 seconds)

Open the **Black Market**. Say nothing for five seconds: every item demonstrates itself.

> "Three stars, a rank and a dare for every level, and gold for permanent upgrades. A replay pays only if you beat your best."

![Black Market](images/black-market.jpg)

## Questions to expect

| Question | Answer |
| --- | --- |
| How much content is there? | Ten levels, five settings, three guard types, a rival thief, three gadgets, six upgrades and ten dares. |
| Are the levels fair? | A test program finishes every level within par, unseen, with no gadgets and no takedowns. It also wins every dare. It runs with the other tests. |
| How long does a level take? | Par is between 55 and 150 turns. Real playing times have not been measured yet. |
| How fast can you add levels? | A level is a text map plus a short list of guards and devices. The tests check that it is well formed and can be finished. |
| Who owns the art and music? | The current game draws its art and generates its audio in code. It uses no stock assets. Most of that code was written with AI coding assistants, as the README explains. |
| Does it run on phones? | Not today. It is a Java desktop game. The rules are separate from the drawing code, which would help a port. |

## Claims to keep accurate

- This is a complete, playable prototype. It is not a released product.
- It has been tested by automated tests and scripted play, not by a group of outside players.
- It is single-player and offline. It has no gamepad support, key remapping or translations.
- It has been tested on Windows only.
- There are no player numbers, retention figures or revenue figures. Do not imply any.

The [release roadmap](RELEASE_ROADMAP.md) covers what funding would pay for next.
