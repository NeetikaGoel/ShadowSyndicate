# Gameplay and architecture

For developers and designers working on the game. To install and play it, see the [README](../README.md).

## Rules

### A turn

Moving, opening a door, waiting, dashing, throwing a lure and dropping smoke each take one turn. Walking into a wall or crate takes none. After the player acts:

1. Guards, cameras and lasers check the player's new position.
2. If the player was not caught, every guard acts. Rivals act on every second turn.
3. Guards, cameras and lasers check again.

Nothing is random. The same moves always give the same result.

### Being seen

| Tile color | Meaning | Result |
| --- | --- | --- |
| Red | 1 or 2 tiles in front of a guard | Caught: lose a life and return to the entrance |
| Amber | Further along a guard's view | Spotted: the guard gives chase and calls others within 6 tiles |
| Violet | In a camera's view | Alarm: the 2 nearest guards come to look |

- Views start one tile wide and widen every two tiles. Walls, crates, closed doors and smoke block them.
- Shadow alcoves hide the player, unless a guard or camera looks in from the next tile. A searching guard sees in from 2 tiles away, and a guard who is already chasing is not fooled at any distance.
- Crossing a live laser raises the same alarm as a camera.
- Being spotted or setting off an alarm loses the Never Seen star. Rewinding past the mistake restores it.
- When the player is caught, guards return to their posts. Stolen gold is kept.

### Guards and rivals

| Character | Sees | Takedown cost | Behavior |
| --- | --- | --- | --- |
| Watchman | 4 tiles | 35% of the blade | Walks a route |
| Sentry | 4 tiles | 35% | Stays in place and turns on a rhythm |
| Captain | 5 tiles | 70% | Walks a route, counts the gold, and falls for a lure only once |
| The Magpie | Nothing | None | Takes the nearest gold pile, and runs when they carry loot and you are within 2 steps. Bump into them to take it all back. Appears in heists 5, 7, 9 and 10 |

Walk into a guard from behind or the side to take them down. A guard who sees a body searches the area.

What guards do when they know something is wrong:

- **Follow.** A guard that loses the player walks up to 3 tiles the way the player was heading, searches for four turns, then returns to its route.
- **Split up.** When an alarm calls two guards, the first goes to the player's position. The second covers the exit if it is open, or cuts in ahead of the player.
- **Count.** A captain who sees an empty spot where gold used to be goes to look, once for each spot. Gold taken by the Magpie counts too.

Guards say what they are doing in speech bubbles. Idle small talk is only decoration.

### Tools

| Tool | Effect |
| --- | --- |
| Smoke bomb | Covers the player's tile and its four neighbors for 5 turns |
| Lure coin | Flies up to 5 tiles. Guards within 9 steps of it go to look |
| Shadow dash | Crosses 2 tiles in one turn. The middle tile is never seen and trips nothing |
| Rewind | Takes back one turn, even a fatal one. Three per heist |
| Whetstone | Restores 50% of the blade |
| Keycard | Opens one locked door |
| Terminal | Shuts down every device on its network |

### Scoring

| Earned by | Gold | Star |
| --- | --- | --- |
| Escaping | What was stolen | Yes |
| Taking the ledger page | 150 | Yes |
| Never being seen | 150 | Yes |
| Finishing within par | 100 | |
| No takedowns | 50 | |
| Winning the heist's dare | 100 | |

Rank S is three stars within par. Three stars is A, two is B and one is C. A replay pays only the amount by which it beats the best payout.

Every heist has one optional dare from the Magpie:

| Dare | Goal | Heists |
| --- | --- | --- |
| Every Last Coin | Leave with all the gold | 1, 4, 7 |
| No Second Chances | Finish without rewinding | 2, 10 |
| Empty Hands | Finish without using a gadget | 3, 6 |
| Rob the Robber | Take at least 50 gold back from the Magpie | 5, 9 |
| Demotion | Take down a captain and still escape | 8 |

Six upgrades are sold at the Black Market, each with two levels: more smoke, lures, dashes, lives and rewinds, and a blade that wears less.

### The ten heists

| # | Heist | Setting | Par | What it adds |
| --- | --- | --- | --- | --- |
| 1 | The Old Quarter | Street | 55 | Moving, light, takedowns |
| 2 | Lantern Row | Street | 80 | Shadows, waiting, two patrols |
| 3 | Customs House | Foundry | 125 | Lure coins, keycards, crates |
| 4 | The Gilded Ward | Mansion | 85 | Smoke, sentries |
| 5 | The Night Market | Street | 115 | The Magpie |
| 6 | Meridian Museum | Museum | 150 | Tripwires, dashing |
| 7 | The Observatory | Museum | 85 | Cameras, terminals |
| 8 | The Foundry | Foundry | 150 | Captains and their memory, whetstone |
| 9 | The Regent's Palace | Mansion | 105 | Everything together |
| 10 | The Grand Vault | Vault | 115 | Golden idols, the ending |

## Code structure

```text
 input                         ActionResult (list of GameEvents)
PlayScreen ──> GameStateManager ──> PlayScreen ──> WorldView, Particles, Audio
                     │
                     └── changes GameState, asks Vision who can see what
```

| Part | Job |
| --- | --- |
| `game.GameState` | Everything about a heist in progress. Plain data that can be copied and saved |
| `game.GameStateManager` | The only class that changes a `GameState`. One method per player action |
| `game.Vision` | The only definition of what can be seen. Rules and colored tiles both use it, so they always agree |
| `game.LevelManager` | The ten levels |
| `enums.Feature`, `game.Dare` | Things worth introducing, and the optional challenges |
| `game.HeistReport`, `PlayerProfile` | Scoring, progress, upgrades and settings |
| `world.LevelDefinition` | The level format |
| `gui.GameCanvas` | Frame loop, scaling, input and fades between screens |
| `gui.Screen` | Base class for every screen, with buttons and dialogs |
| `gui.WorldView` | Draws a heist: movement, light, danger tiles, characters |
| `gui.TileArt`, `ActorArt`, `Portraits`, `Art` | The drawings. All art is Java2D code |
| `gui.Demos` | A short looping scene for every `Feature`, used by the market, the briefings and the field guide |
| `gui.CityMap`, `Landmarks`, `LiveFeed` | The city, its ten buildings, and the live footage in each case file |
| `gui.Briefing`, `Chatter` | The opening of a heist, and what guards say |
| `gui.Sprites` | Keeps finished drawings as images so frames stay fast |
| `gui.Reel` | Paints detailed animations on background threads |
| `audio.Audio` | Mixes sound on its own thread. Does nothing if there is no sound device |
| `audio.Sound`, `Track`, `Score` | Recipes for effects and music |
| `util.SaveFiles` | Reads and writes `profile.json` and `heist.json` |

### Design choices

- **Events, not callbacks.** The rules never call the screen. They return a list of what happened, and `PlayScreen.react` turns each event into movement, particles, sound and a message. The tests can therefore run the real rules without a window.
- **Copies for rewind and preview.** Rewind restores a saved copy of the state. The Tab preview runs one enemy turn on a copy.
- **One coordinate system.** Screens are drawn in virtual units, at least 1600 by 1080, and scaled to the window.
- **Safe saves.** Files are written to a temporary file first, then swapped in. A damaged file is ignored, not fatal.

### Drawing speed

Smooth shapes and gradients are slow to redraw every frame, so anything that does not change is kept as an image. Busy menu animations are painted on background threads at about 32 pictures a second, and the window thread only copies the newest one. On the development laptop a heist frame takes about 8 to 12 ms, which fits in the 16.7 ms available at 60 frames a second. `.\build.bat uitest` prints the timings for your computer.

## Adding a level

1. Add a `LevelDefinition` to the list in `LevelManager`. Rows and columns count from 0 at the top left.

   ```java
   new LevelDefinition(11, "The Clock Tower", Theme.STREET,
       "#########",
       "#S..$..K#",
       "#.##.##.#",
       "#L~..D.E#",
       "#########")
       .patrol(1, 3, 1, 6)
       .loadout(1, 0, 0)
       .par(40)
       .debut(Feature.LURE)
       .stakes(2, Dare.EVERY_COIN)
       .story("Briefing text.", "First tip.", "Second tip.")
   ```

2. Use these map symbols:

   | Symbol | Tile | Symbol | Tile |
   | --- | --- | --- | --- |
   | `#` | Wall | `$` | Gold (25) |
   | `X` | Crate | `G` | Idol (100) |
   | `.` | Floor | `L` | Ledger page |
   | `~` | Shadow | `K` | Keycard |
   | `D` | Locked door | `s` | Smoke bomb |
   | `T` | Terminal | `c` | Lure coin |
   | `S` | Start | `w` | Whetstone |
   | `E` | Exit | | |

3. Add guards and devices with `patrol`, `circuit`, `captain`, `sentry`, `rival`, `camera`, `laser` and `pulse`. Devices in group 1 are switched off by a terminal. Group 0 devices never are.
4. `debut` lists up to two features for the briefing to introduce. `stakes` sets the heat from 1 to 5 and the dare.
5. The city map needs a position for the new level in `CityMap.PLACES` and a building in `Landmarks`.
6. Run `.\build.bat test`. It checks the map, and a search program must be able to finish the level unseen. It prints the number of turns it took; set par about 10% above that.

## Tests

| Command | Checks |
| --- | --- |
| `.\build.bat test` | 23 rule tests, including a full unseen solution of every level and of every dare, then every sound and piece of music |
| `.\build.bat uitest` | Opens the real window, wins level 1 with key presses, saves, changes the volume, switches to full screen and measures frame time |

Run the window test on a computer you are not using at that moment, because it needs the keyboard focus. It uses a temporary save folder.

To render every screen to image files without opening a window, run `.\build.bat test` and then:

```powershell
java "-Dshadow.home=out\shots-save" -cp "out;lib/*" gui.Screenshots out\shots
```

## Options for developers

| Option | Effect |
| --- | --- |
| `-Dshadow.home=FOLDER` | Keep saves in another folder |
| `-Dshadow.unlock=true` | Open every heist |
| `-Dshadow.mute=true` | Never open the sound device |
