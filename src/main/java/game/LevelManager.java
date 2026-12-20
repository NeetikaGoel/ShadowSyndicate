package game;

import static enums.Direction.DOWN;
import static enums.Direction.LEFT;
import static enums.Direction.RIGHT;
import static enums.Direction.UP;

import enums.Feature;
import world.LevelDefinition;
import world.LevelDefinition.Theme;

/** The ten authored heists, in campaign order. Coordinates are row, column from the top-left corner. */
public final class LevelManager {
    private static final LevelDefinition[] LEVELS = {
        new LevelDefinition(1, "The Old Quarter", Theme.STREET,
            "#################",
            "#S..$...#...$...#",
            "#.##.##.#.####..#",
            "#.#...#.$.#..#.$#",
            "#.#.$.#...#L.#..#",
            "#...#...#.#.##..#",
            "#.#####.#...$.#.#",
            "#...$...#.#..$.E#",
            "#################")
            .patrol(1, 10, 1, 15, 6, 15)
            .par(55)
            .debut(Feature.WATCHMAN, Feature.TAKEDOWN)
            .stakes(1, Dare.EVERY_COIN)
            .story("The Regent melted the city's savings and hid the proof in a ledger torn into ten pages. Page one is "
                    + "in the Old Quarter. One bored watchman. Nice and easy.",
                "Arrow keys or W A S D to move. The world only moves when you do.",
                "Take 80% of the gold to open the exit. The ledger page is worth a star."),

        new LevelDefinition(2, "Lantern Row", Theme.STREET,
            "####################",
            "#S...#....$...#...E#",
            "#.##.#.######.#.##.#",
            "#.$#...#~..$#...#$.#",
            "#..#.#.#.##...#.#..#",
            "#.##.#...##.#.#...##",
            "#....#.#....#.~.#..#",
            "#.##.#.#.##.#.#.##.#",
            "#$..~...$....$#..L.#",
            "####################")
            .patrol(8, 6, 8, 13)
            .patrol(1, 15, 8, 15)
            .par(80)
            .debut(Feature.SHADOW, Feature.REWIND)
            .stakes(1, Dare.NO_REWIND)
            .story("Two watchmen share this street and neither trusts the other. Learn their rhythm, then slip between "
                    + "them.",
                "Press Space to wait a turn and let a patrol pass.",
                "Hold Tab to see where every light will fall next turn."),

        new LevelDefinition(3, "Customs House", Theme.FOUNDRY,
            "#####################",
            "#S..X...#..$..#....$#",
            "#...X.X.#.XX..#.XX..#",
            "#.X...X.....X.#.$X..#",
            "#.X.$.#.XX....D.....#",
            "#...###.$X..#.#..X.L#",
            "###.#...X...#.#######",
            "#...#.X...X.#..$...X#",
            "#.X...X.$...###.X...#",
            "#$X.X.....#..K#.~..E#",
            "#####################")
            .patrol(3, 7, 3, 11, 8, 11)
            .patrol(7, 15, 7, 18, 9, 18)
            .loadout(0, 2, 0)
            .par(125)
            .debut(Feature.LURE, Feature.KEYCARD)
            .stakes(2, Dare.EMPTY_HANDS)
            .story("The page sits in a locked customs cage. Somebody on the dock dropped a keycard. Somebody always "
                    + "does.",
                "Press 2, then a direction, to throw the coin.",
                "Crates block movement and sight. Use them."),

        new LevelDefinition(4, "The Gilded Ward", Theme.MANSION,
            "######################",
            "#S...#~......~#..$..L#",
            "#.##.#.##.###.#.####.#",
            "#.#$.#.#$..#..~.#$...#",
            "#.#..#.#.#.#.##.#.##.#",
            "#.##.#...#...#..~..#.#",
            "#..~.#.#.###.#.##.##.#",
            "##.#.#.#..$#.~....#..#",
            "#$.#.D.##.##.#.##.#.##",
            "#.K#.#....$..#..$...E#",
            "######################")
            .patrol(1, 6, 1, 13)
            .patrol(9, 7, 9, 12, 5, 12)
            .patrol(7, 14, 7, 17, 9, 17)
            .sentry(3, 18, 3, LEFT, RIGHT)
            .loadout(1, 1, 0)
            .par(85)
            .debut(Feature.SMOKE, Feature.SENTRY)
            .stakes(2, Dare.EVERY_COIN)
            .story("Old money, thick curtains, and a sentry who never leaves the hall. The curtains are on our side.",
                "Press 1 to drop smoke on yourself and the four tiles around you.",
                "Guards who are searching look deeper into the curtains than calm ones."),

        new LevelDefinition(5, "The Night Market", Theme.STREET,
            "#######################",
            "#S..$...X...$..X..#..L#",
            "#.XX.XX...XX.X.XX.#.X.#",
            "#.X...X.X..X.X....D...#",
            "#...$...X.~..$..X.#.$X#",
            "##.XX.X...XX.XX.X.#..##",
            "#..X..X.X..X....~.###.#",
            "#.$X.~..XX.$.X.XX.....#",
            "#..XX.X.....XX..X.X$X.#",
            "#.$...X.XX.~.....$..X.#",
            "#K.X....$..X.XX.X....E#",
            "#######################")
            .patrol(1, 7, 10, 7)
            .patrol(2, 17, 7, 17, 7, 21)
            .patrol(9, 12, 9, 16)
            .rival(6, 14)
            .loadout(1, 1, 0)
            .par(115)
            .debut(Feature.RIVAL)
            .stakes(2, Dare.PICKPOCKET)
            .story("Bad news: the Magpie got here first. Good news: they carry everything they steal, and they are slow.",
                "The Magpie moves every other turn, and runs when you get close. Corner them.",
                "Robbing a rival does not wear your blade."),

        new LevelDefinition(6, "Meridian Museum", Theme.MUSEUM,
            "#######################",
            "#S....#...$...#...$...#",
            "#.###.#.#.#.#.#.#.#.#.#",
            "#.#$..................#",
            "#.#.#.#.#.#.#.#.#.#.#.#",
            "#...#.#...L...#...$...#",
            "###.#.#########.#####.#",
            "#$..#.~.......#.#T..#.#",
            "#.#.###.#.#.#.#.#...#.#",
            "#.#.....$.~.$.....$.~.#",
            "#...#.#.#.#.#.#.#.###E#",
            "#######################")
            .circuit(1, 15, 1, 21, 5, 21, 5, 15)
            .patrol(9, 4, 9, 17)
            .patrol(3, 7, 3, 13)
            .laser(5, 9, 1, true, 1)
            .laser(5, 11, 1, true, 1)
            .pulse(3, 6, 1, false, 2, 2, 0, 0)
            .pulse(9, 19, 1, false, 2, 3, 0, 0)
            .loadout(1, 1, 1)
            .par(150)
            .debut(Feature.LASER, Feature.DASH)
            .stakes(3, Dare.EMPTY_HANDS)
            .story("The page is on display behind glass and tripwires. There is a security terminal in the archive room.",
                "Press 3, then a direction, to dash.",
                "Step on the terminal to cut the power to the wired beams."),

        new LevelDefinition(7, "The Observatory", Theme.MUSEUM,
            "#######################",
            "#S..#....$....#...$...#",
            "#.#.#.##.#.##.#.##.##.#",
            "#.#...#..~..#...#...#.#",
            "#.#.#.#.###.#.#.#.L.#.#",
            "#...#...#$#...#.##.##.#",
            "#.###.#.#.#.#.#..~....#",
            "#$.T#.#.....#.###.#.#.#",
            "#.#.#.##.#.##.#K..#.#$#",
            "#.~...........D...#...#",
            "#.#.#.#.#.#.#.###.#.#.#",
            "#$..#...$..~..#...$..E#",
            "#######################")
            .patrol(9, 4, 9, 13)
            .circuit(1, 15, 1, 21, 6, 21, 6, 15)
            .patrol(1, 6, 1, 13)
            .rival(5, 12)
            .camera(3, 12, 4, 3, 1, LEFT, RIGHT)
            .camera(9, 18, 4, 4, 1, LEFT, RIGHT)
            .camera(12, 10, 4, 4, 1, UP, UP, LEFT)
            .loadout(1, 1, 1)
            .par(85)
            .debut(Feature.CAMERA, Feature.TERMINAL)
            .stakes(3, Dare.EVERY_COIN)
            .story("They bolted cameras next to the telescopes. The Magpie came for the view, and for everything that "
                    + "shines in it.",
                "The terminal in the west wing blinds every camera.",
                "When an alarm rings, guards split up. Once the exit is open, one of them will cover it."),

        new LevelDefinition(8, "The Foundry", Theme.FOUNDRY,
            "########################",
            "#S..#...$...X....#..$..#",
            "#.X.#.XX.XX.X.XX.#.XX.X#",
            "#.X...X...X...X..D.X..L#",
            "#...X.X.$.X.X.X..#.X.$.#",
            "##.####.X.#.#.####.XX.##",
            "#$.....~..#......~.....#",
            "#.XX.###.##.##.###.XX.T#",
            "#.X..#K..w..#.$..#.X...#",
            "#.X$.#.XX.X.#.XX.#...X.#",
            "#.XX...X..X...X......X.#",
            "#....#...$..#....$.#..E#",
            "########################")
            .captain(6, 2, 6, 9)
            .patrol(1, 5, 1, 11, 4, 11)
            .patrol(6, 11, 6, 22)
            .captain(11, 13, 11, 18, 8, 18)
            .pulse(10, 12, 1, false, 3, 2, 0, 0)
            .laser(10, 22, 1, true, 1)
            .laser(11, 21, 1, false, 1)
            .loadout(1, 1, 1)
            .par(150)
            .debut(Feature.CAPTAIN, Feature.MEMORY)
            .stakes(4, Dare.DEMOTION)
            .story("This is where the gold was melted. Captains run the floor: sharper eyes, thicker armor, longer "
                    + "memories.",
                "A captain costs twice as much blade to take down.",
                "A whetstone restores half of your blade. There is one near the keycard."),

        new LevelDefinition(9, "The Regent's Palace", Theme.MANSION,
            "##########################",
            "#S...#....$....#...~....L#",
            "#.##.#.##.##.#.#.##.##.#.#",
            "#.#..~.#...#.#...#$..#.#.#",
            "#.#.##.#.$.#.####.##.#...#",
            "#....#.#...#......#~.###D#",
            "####.#.##.##.####.#.....$#",
            "#$...~........#...#.##.#.#",
            "#.##.####.###.#.#.~..#.#.#",
            "#.#K.#$.~...#.#.#.##.#...#",
            "#.##.#.####.#...#..#...#.#",
            "#..~.#....#.~.#...$#.#.#.#",
            "#$.#...##...#T#.#....#..E#",
            "##########################")
            .patrol(1, 6, 1, 14)
            .patrol(7, 2, 7, 13)
            .patrol(5, 12, 5, 17, 11, 17)
            .captain(6, 19, 6, 22, 12, 22)
            .sentry(1, 22, 4, LEFT, DOWN)
            .rival(11, 8)
            .camera(7, 14, 4, 4, 1, LEFT, RIGHT)
            .pulse(9, 23, 1, false, 2, 3, 0, 1)
            .pulse(12, 23, 1, false, 2, 3, 1, 1)
            .loadout(1, 1, 1)
            .par(105)
            .stakes(4, Dare.PICKPOCKET)
            .story("The Regent is home tonight. So is the Magpie. Try not to wake either of them.",
                "Captains also notice what the Magpie takes. That can work for you.",
                "A guard who loses you follows the way you were heading. Turn a corner, then turn another."),

        new LevelDefinition(10, "The Grand Vault", Theme.VAULT,
            "##########################",
            "#S..#.....$.....#..$..#K.#",
            "#.#.#.##.####.#.#.###.#..#",
            "#.#...#.~....#..~...#...T#",
            "#.###.#.####.#.####.###.##",
            "#...#...#..#...#..$.....~#",
            "#.#.###.#.$#.#.#.###.##..#",
            "#$#.~........#...#G..L#.$#",
            "#.#.###.#..#.#.#.#GGG.#..#",
            "#...#...####...#.###D##.##",
            "#.###.#......#.#.....~...#",
            "#.#...#.##.#.#.###.##.##.#",
            "#.~.#.~.#$.#...#$..#...#.#",
            "#...#...#..#.#...~...#..E#",
            "##########################")
            .patrol(13, 1, 9, 1, 9, 3, 5, 3)
            .patrol(1, 5, 1, 15, 3, 15)
            .patrol(10, 7, 10, 12, 5, 12)
            .captain(5, 16, 5, 23, 10, 23)
            .captain(10, 16, 10, 22)
            .patrol(13, 14, 13, 20)
            .rival(11, 4)
            .camera(3, 13, 4, 4, 1, LEFT, RIGHT)
            .laser(10, 20, 1, false, 1)
            .pulse(7, 11, 1, false, 3, 2, 0, 0)
            .loadout(1, 1, 2)
            .par(115)
            .debut(Feature.IDOL)
            .stakes(5, Dare.NO_REWIND)
            .story("The last page, and everything they stole from this city. The Magpie wants it too. Take the idols. "
                    + "Take the ledger. Vanish.",
                "You need idols from the vault to reach your quota.",
                "The beam at the vault door never sleeps. Find its terminal.")
    };

    private LevelManager() { }

    public static int count() { return LEVELS.length; }

    public static LevelDefinition get(int levelId) {
        if (levelId < 1 || levelId > LEVELS.length) throw new IllegalArgumentException("Unknown heist: " + levelId);
        return LEVELS[levelId - 1];
    }
}
