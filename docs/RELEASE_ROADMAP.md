# Release roadmap

## Where the game stands

The prototype can be played from the title screen to the ending. It is ready to demonstrate. It is not ready to sell, mainly because outside players have not tested it and the Windows app is not signed.

| Area | Status |
| --- | --- |
| Ten heists, story and ending | Done |
| Guards, machines, gadgets, rival, rewind | Done |
| Stars, ranks, dares, upgrades, saved progress, resume | Done |
| Guards that follow, split up and remember | Done |
| Living city map, case files, animated briefings and shop | Done |
| Drawn art, animation, lighting, full screen | Done |
| Sound effects and reactive music | Done. Needs a listening review by a person |
| In-game field guide | Done |
| Automated tests for rules, audio and the window | Done |
| Jar build | Done |
| Windows app folder | Builds, but is unsigned and may be blocked by Windows |
| Testing with outside players | Not started |
| Gamepad, key remapping, translations | Not started |
| macOS and Linux testing | Not started |

## Next steps

### 1. Put it in front of players

- Watch at least five people who have never seen the game play the first three heists without help.
- Note where they stop, what they misread and which rules they never discover.
- Measure real playing time for each level and adjust par and difficulty.

### 2. Make it easier for everyone to play

- Show danger with patterns as well as color, and test with color-blind players. Red zones already have a hatch pattern.
- Add key remapping, gamepad support and a text size setting.
- Try the game on small and very high resolution screens, and on slower computers.

### 3. Package it properly

- Get a code signing certificate and sign the Windows app, then add an installer.
- Test on a computer without Java.
- Add a version number to the title screen and to saved files.
- Include the Gson license (Apache 2.0) and a credits screen.

### 4. Grow the content

- Build a level editor on top of the existing text format.
- Add a daily heist with a shared score.
- Add a second chapter with new guard behavior.

## Release checklist

- [x] Every level can be finished within par without gadgets or takedowns (automated)
- [x] Displayed danger always matches what the guards see (automated)
- [x] Gold is never created or lost (automated)
- [x] Progress and unfinished heists survive a restart (automated)
- [x] The game builds from a clean checkout with one command
- [ ] The game has been tried on a computer without a sound device (the code handles it)
- [ ] Five or more outside players have finished the first three heists without help
- [ ] The Windows app is signed and starts on a computer without Java
- [ ] Color, text size and keyboard access have been reviewed with players
- [ ] Music and effects have been reviewed by ear on speakers and headphones
- [ ] Licenses and credits are included in the download
- [ ] The AI assistance disclosure in the README meets the rules of the chosen store

## Branches

Each stage is its own branch and can be built and played by itself. Each one continues from the branch above it. Nothing has been merged into `main`.

| Branch | Contents |
| --- | --- |
| `checkpoint/pre-upgrade-2026-12-19` | The project before the upgrade work |
| `stage/01-neon-command-center` | First command screen and board |
| `stage/02-reliable-heist-loop` | Early rule fixes |
| `stage/03-investor-demo-and-release-docs` | First demo documents |
| `checkpoint/pre-rework-2026-12-20` | Local changes saved before the rework |
| `stage/04-ten-heist-engine` | New rules engine, ten levels and tests |
| `stage/05-game-renderer` | All new screens, art and animation |
| `stage/06-sound-and-music` | Audio, volume settings and packaging tasks |
| `stage/07-docs-and-release` | Documents, demo mode and VS Code tasks |
| `stage/08-living-city` | New title, city map, briefings and shop, smarter guards, dares. Start here |
