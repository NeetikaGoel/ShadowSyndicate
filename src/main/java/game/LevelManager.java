package game;

import static enums.Direction.DOWN;
import static enums.Direction.LEFT;
import static enums.Direction.RIGHT;
import static enums.Direction.UP;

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
            .story("The Regent melted the city's savings and hid the proof in a ledger torn into ten pages. "
                    + "Page one is in the Old Quarter. One bored watchman. Nice and easy.",
                "Move with the arrow keys or W A S D. The world only moves when you do.",
                "Collect 80% of the gold to open the exit. The torn ledger page is worth a star.",
                "Red tiles: caught at once. Amber tiles: spotted, and the guard gives chase.",
                "Walk into a guard from behind or the side to take them down. It wears your blade."),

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
            .story("Two watchmen share this street and neither trusts the other. Learn their rhythm, then slip between them.",
                "Dark alcoves hide you. A guard must stand right beside one to see you in it.",
                "Press Space to wait a turn and let a patrol pass.",
                "Hold Tab to see where every cone will be next turn.",
                "Made a mistake? Press Z to rewind one turn. You have three rewinds per heist."),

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
            .story("The page sits in a locked customs cage. Somebody on the dock dropped a keycard. Somebody always does.",
                "Press 2, then a direction, to throw a lure coin. Guards who hear it go and look.",
                "Keycards open any locked door. Opening a door takes a turn.",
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
            .story("Old money, thick curtains, and a sentry who never leaves the hall. The curtains are on our side.",
                "Press 1 to drop smoke. Nobody sees into it, out of it or through it.",
                "Sentries stay put but turn on a steady rhythm. Count it."),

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
            .story("Bad news: the Magpie got here first. Good news: they carry everything they steal, and they are slow.",
                "Rivals grab gold every other turn. Bump into one to take all of it back.",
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
            .story("The page is on display behind glass and tripwires. There is a security terminal in the archive room.",
                "Lasers raise the alarm. Some pulse: cross while they are dark.",
                "Step on a terminal to shut down the linked lasers and cameras.",
                "Press 3, then a direction, to dash two tiles. Beams and eyes miss the middle one."),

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
            .camera(3, 12, 4, 3, 1, LEFT, RIGHT)
            .camera(9, 18, 4, 4, 1, LEFT, RIGHT)
            .camera(12, 10, 4, 4, 1, UP, UP, LEFT)
            .loadout(1, 1, 1)
            .par(100)
            .story("They bolted cameras next to the telescopes. A camera cannot grab you, but it can ruin your evening.",
                "Cameras sweep on a timer. If one sees you, the two nearest guards come running.",
                "The terminal in the west wing shuts every camera down."),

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
            .story("This is where the gold was melted. Captains run the floor: sharper eyes, thicker armor.",
                "Captains see five tiles and cost twice as much blade to take down.",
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
            .story("The Regent is home tonight. So is the Magpie. Try not to wake either of them.",
                "A guard who finds a body will search the area. Choose where you leave them."),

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
            .camera(3, 13, 4, 4, 1, LEFT, RIGHT)
            .laser(10, 20, 1, false, 1)
            .pulse(7, 11, 1, false, 3, 2, 0, 0)
            .loadout(1, 1, 2)
            .par(155)
            .story("The last page, and everything they stole from this city. Take the idols. Take the ledger. Vanish.",
                "Each idol is worth four piles of gold. You need the vault to reach your quota.",
                "The beam at the vault door never sleeps. Find its terminal.")
    };

    private LevelManager() { }

    public static int count() { return LEVELS.length; }

    public static LevelDefinition get(int levelId) {
        if (levelId < 1 || levelId > LEVELS.length) throw new IllegalArgumentException("Unknown heist: " + levelId);
        return LEVELS[levelId - 1];
    }
}
