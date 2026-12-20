package gui;

import static gui.Art.Align.LEFT;

import enums.Direction;
import enums.Feature;
import enums.GuardType;
import enums.ItemType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;

/** Illustrated rules. The pictures use the same drawing code as the game itself. */
final class GuideScreen extends Screen {
    /** Draws inside a box 192 wide and 128 tall. */
    private interface Sketch { void draw(Graphics2D g, double t); }

    private static final class Entry {
        final String title;
        final String text;
        final Sketch sketch;
        final Feature feature;

        /** An entry acted out by the same little scenes the market and the briefings use. */
        Entry(String title, String text, Feature feature) {
            this.title = title;
            this.text = text;
            this.feature = feature;
            sketch = null;
        }

        Entry(String title, String text, Sketch sketch) {
            this.title = title;
            this.text = text;
            this.sketch = sketch;
            feature = null;
        }
    }

    private static final String[] TABS = {"THE JOB", "STAYING HIDDEN", "GADGETS", "WHO IS WATCHING", "MACHINES", "SCORING"};
    private static final Entry[][] PAGES = {
        {
            new Entry("Every step is a turn",
                "Move with the arrow keys or W A S D, or click a tile. Guards only move when you do, so take your time.",
                (g, t) -> {
                    floor(g);
                    boolean walking = t % 2 < 0.6;
                    ActorArt.player(g, 32 + Art.easeInOut(t % 2 / 0.6) * 64, 82, Direction.RIGHT, walking ? t * 10 : 0, t, false);
                }),
            new Entry("Take the gold",
                "Collect 80% of the gold on the map. The bar at the top shows how much you still need.",
                (g, t) -> {
                    floor(g);
                    ActorArt.item(g, ItemType.GOLD, 48, 62, t);
                    ActorArt.item(g, ItemType.IDOL, 136, 62, t);
                }),
            new Entry("Reach the exit",
                "The gate opens the moment you have enough. Step onto it to finish the heist.",
                (g, t) -> {
                    floor(g);
                    ActorArt.exit(g, 12, 32, t, false);
                    ActorArt.exit(g, 112, 32, t, true);
                }),
            new Entry("Recover the ledger page",
                "One torn page is hidden in every level. It is optional, hard to reach and worth a star.",
                (g, t) -> {
                    floor(g);
                    ActorArt.item(g, ItemType.LEDGER, 96, 64, t);
                }),
            new Entry("Wait and rewind",
                "Space waits one turn. Z takes back your last turn, even a fatal one, but rewinds are limited.",
                Feature.REWIND),
            new Entry("Three lives",
                "Being caught costs a life and sends you back to the entrance. You keep everything you stole.",
                (g, t) -> {
                    for (int i = 0; i < 3; i++) Art.icon(g, Art.Icon.HEART, 36 + i * 60, 64, 48 + 5 * Math.sin(t * 4 + i));
                })
        },
        {
            new Entry("Red means caught",
                "The two tiles in front of a guard are red. Step there and you are caught at once.",
                (g, t) -> {
                    floor(g);
                    threat(g, 64, Art.RED);
                    threat(g, 128, Art.RED);
                    ActorArt.guard(g, GuardType.WATCHMAN, 32, 82, Direction.RIGHT, 0, t, false);
                }),
            new Entry("Amber means spotted",
                "Further away they only notice you. They give chase, and you lose the Never Seen star.",
                (g, t) -> {
                    floor(g);
                    threat(g, 64, Art.RED);
                    threat(g, 128, Art.AMBER);
                    ActorArt.guard(g, GuardType.WATCHMAN, 32, 82, Direction.RIGHT, 0, t, true);
                }),
            new Entry("Read the arrows",
                "The arrow beside a guard shows what they do next. Solid: walk that way. Hollow: turn that way.",
                (g, t) -> {
                    floor(g);
                    ActorArt.guard(g, GuardType.WATCHMAN, 70, 82, Direction.RIGHT, 0, t, false);
                    Art.fill(g, Color.WHITE, Art.poly(112, 52, 128, 62, 112, 72, 117, 62));
                }),
            new Entry("See the next turn",
                "Hold Tab to outline every tile that will be watched after the guards move.",
                (g, t) -> {
                    floor(g);
                    Art.icon(g, Art.Icon.EYE, 32, 62, 44);
                    for (int i = 0; i < 2; i++) {
                        g.setColor(Art.AMBER);
                        g.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 4, new float[]{9, 7}, (float) (t * 14 % 16)));
                        g.draw(Art.round(72 + i * 64, 40, 48, 48, 10));
                    }
                }),
            new Entry("Use the dark",
                "Curtained alcoves hide you, unless a guard looks in from right beside you. Searching guards see in from two tiles away.",
                Feature.SHADOW),
            new Entry("Strike from behind",
                "Walk into a guard who is not facing you to knock them out. It wears your blade, and others notice a body.",
                Feature.TAKEDOWN)
        },
        {
            new Entry("Smoke bomb  [1]",
                "Fills your tile and its four neighbors for five turns. Nobody sees into it, out of it or through it.",
                Feature.SMOKE),
            new Entry("Lure coin  [2]",
                "Press 2, then a direction. It flies up to five tiles, and guards who hear it walk over. A captain falls for it once.",
                Feature.LURE),
            new Entry("Shadow dash  [3]",
                "Press 3, then a direction. You cross two tiles in one turn, and nothing sees or trips on the middle one.",
                Feature.DASH),
            new Entry("Whetstone",
                "Some levels hide one. It restores half of your blade, enough for at least one more takedown.",
                (g, t) -> {
                    floor(g);
                    ActorArt.item(g, ItemType.WHETSTONE, 96, 62, t);
                }),
            new Entry("The Black Market",
                "Spend your gold on permanent upgrades: extra gadgets, lives, rewinds and a stronger blade.",
                (g, t) -> Art.icon(g, Art.Icon.COINS, 96, 64, 84)),
            new Entry("Keycards and doors",
                "A keycard opens any one door. Walk into the door to unlock it. This takes a turn.",
                Feature.KEYCARD)
        },
        {
            new Entry("Watchman",
                "Walks a fixed route and sees four tiles ahead. A takedown wears your blade by 35%.",
                Feature.WATCHMAN),
            new Entry("Sentry",
                "Never leaves the post but turns on a steady rhythm. Count the turns, then pass behind.",
                Feature.SENTRY),
            new Entry("Captain",
                "Sees five tiles and wears armor. A takedown costs 70% of your blade.",
                Feature.CAPTAIN),
            new Entry("The Magpie",
                "A rival thief, one step every other turn. Once loaded they run from you, so corner them and take it all back.",
                Feature.RIVAL),
            new Entry("Captains count the gold",
                "A captain who sees an empty spot where gold used to be goes looking. It works on gold the Magpie took, too.",
                Feature.MEMORY),
            new Entry("Guards think together",
                "Lose one and they follow the way you were heading. When an alarm rings they split up, and may cover the open exit.",
                (g, t) -> {
                    floor(g);
                    ActorArt.exit(g, 128, 32, t, true);
                    ActorArt.guard(g, GuardType.WATCHMAN, 112, 84, Direction.LEFT, 0, t, true);
                    ActorArt.guard(g, GuardType.WATCHMAN, 20 + 34 * Art.wave(t, 1.6), 84, Direction.RIGHT, t * 9, t, true);
                })
        },
        {
            new Entry("Laser",
                "Crossing a live beam raises the alarm. Some beams pulse. A fast blink means it is about to switch on.",
                Feature.LASER),
            new Entry("Camera",
                "Sweeps a violet cone. It cannot catch you, but it sends the two nearest guards to your position.",
                Feature.CAMERA),
            new Entry("Terminal",
                "Step on it to shut down every laser and camera wired to the network. A few run on their own power.",
                Feature.TERMINAL),
            new Entry("Crates and walls",
                "They block both movement and sight. A closed door does too.",
                (g, t) -> {
                    floor(g);
                    Art.fill(g, new Color(140, 90, 50), Art.round(68, 38, 56, 52, 6));
                    Art.fill(g, new Color(190, 134, 78), Art.round(68, 34, 56, 24, 6));
                    Art.line(g, new Color(196, 130, 74), 3, 73, 62, 119, 86);
                })
        },
        {
            new Entry("Escape", "The first star. Reach the exit with enough gold.", (g, t) -> star(g, 0)),
            new Entry("Ledger page", "The second star. Leave with the torn page.", (g, t) -> star(g, 1)),
            new Entry("Never seen",
                "The third star. No guard, camera or laser may notice you. Rewinding a mistake keeps it.",
                (g, t) -> star(g, 2)),
            new Entry("Rank S",
                "Three stars within par. Our test bot beats every par without a gadget or a takedown.",
                (g, t) -> {
                    Art.outline(g, Art.GOLD, 5, Art.oval(96, 64, 46, 46));
                    Art.text(g, "S", 96, 86, Art.display(62), Art.GOLD, Art.Align.CENTER);
                }),
            new Entry("Bonuses and replays",
                "Extra gold for staying within par and for leaving every guard standing. Replays pay for beating your best.",
                (g, t) -> Art.icon(g, Art.Icon.COINS, 96, 64, 84)),
            new Entry("The Magpie's dares",
                "Every heist has one optional dare. Win it for 100 gold and a wax seal on the city map.",
                (g, t) -> CityMap.seal(g, 96, 64, 44 + 3 * Math.sin(t * 3)))
        }
    };

    private final Reel[] stages = new Reel[6];
    private final Sprites.Layer[] cards = new Sprites.Layer[6];
    private final Sprites.Layer backdrop = new Sprites.Layer();
    private final Screen parent;
    private int page;
    private double pageAge;

    GuideScreen(GameCanvas canvas, Screen parent) {
        super(canvas);
        this.parent = parent;
        for (int i = 0; i < stages.length; i++) {
            stages[i] = new Reel();
            cards[i] = new Sprites.Layer();
        }
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            buttons.add(new Button(TABS[i], () -> open(index)));
        }
        buttons.add(new Button("CLOSE", this::back).style(Button.Style.PRIMARY));
        open(0);
    }

    void open(int index) {
        page = Math.floorMod(index, TABS.length);
        pageAge = 0;
        for (int i = 0; i < TABS.length; i++) buttons.get(i).style(i == page ? Button.Style.PRIMARY : Button.Style.QUIET);
    }

    @Override
    void back() { canvas.go(parent); }

    @Override
    void keyDown(int code) {
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D || code == KeyEvent.VK_TAB) open(page + 1);
        else if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) open(page - 1);
        else if (code == KeyEvent.VK_H || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_F1) back();
        else navigate(code);
    }

    @Override
    void update(double dt) { pageAge += dt; }

    private static void floor(Graphics2D g) {
        for (int i = 0; i < 3; i++) {
            Art.fill(g, i % 2 == 0 ? new Color(66, 76, 112) : new Color(58, 67, 100), new Rectangle2D.Double(i * 64, 32, 64, 64));
            Art.outline(g, new Color(20, 22, 44), 1.4, new Rectangle2D.Double(i * 64, 32, 64, 64));
        }
    }

    private static void threat(Graphics2D g, double x, Color color) {
        Art.fill(g, Art.alpha(color, 0.45), new Rectangle2D.Double(x, 32, 64, 64));
        Art.outline(g, color, 2.4, new Rectangle2D.Double(x + 1, 33, 62, 62));
    }

    private static void star(Graphics2D g, int lit) {
        for (int i = 0; i < 3; i++) Art.icon(g, Art.Icon.STAR, 36 + i * 60, 64, i == lit ? 62 : 46, i == lit ? null : new Color(52, 55, 90));
    }

    @Override
    void paint(Graphics2D g, double w, double h) {
        backdrop.draw(g, "", 0, 0, w, h, p -> {
            Skyline.paint(p, w, h, 0, 0.78, false);
            Art.goldText(p, "Field Guide", 70, 104, 64, LEFT);
        });
        buttons.get(TABS.length).at(w - 240, 56, 170, 52).draw(g);
        double tab = (w - 140 - (TABS.length - 1) * 12) / TABS.length;
        for (int i = 0; i < TABS.length; i++) buttons.get(i).at(70 + i * (tab + 12), 142, tab, 52).draw(g);

        Entry[] entries = PAGES[page];
        int rows = (entries.length + 1) / 2;
        double cw = (w - 140 - 26) / 2;
        double ch = Math.min(252, (h - 290 - (rows - 1) * 24) / rows);
        for (int i = 0; i < entries.length; i++) {
            double in = Art.easeOut((pageAge - i * 0.05) / 0.3);
            double x = 70 + (i % 2) * (cw + 26);
            double y = 226 + (i / 2) * (ch + 24) + (1 - in) * 26;
            Composite old = Art.fade(g, in);
            double sw = Math.min(400, cw * 0.44);
            double sh = ch - 32;
            Entry entry = entries[i];
            int seat = i;
            cards[i].draw(g, page + "", x - 5, y - 5, cw + 14, ch + 18, p -> {
                p.translate(5, 5);
                Art.panel(p, 0, 0, cw, ch);
                double tx = sw + 40;
                Art.shadowText(p, entry.title, tx, 50, Art.bold(cw < 760 ? 23 : 27), Art.GOLD, LEFT);
                Art.paragraph(p, entry.text, tx, 86, cw - sw - 64, Art.body(cw < 760 ? 18 : 21), Art.TEXT);
            });
            stages[i].draw(g, time, x + 16, y + 16, sw, sh, p -> {
                if (entry.feature != null) {
                    Demos.play(p, entry.feature, 0, 0, sw, sh, time + seat * 1.1);
                    return;
                }
                p.clip(Art.round(0, 0, sw, sh, 16));
                Art.vertical(p, new Color(20, 22, 48), new Color(9, 10, 24), 0, sh, Art.round(0, 0, sw, sh, 16));
                Art.glow(p, sw / 2, sh / 2, sh, new Color(120, 110, 220), 0.16);
                double size = sh / 150;
                p.translate(sw / 2 - 96 * size, sh / 2 - 64 * size);
                p.scale(size, size);
                entry.sketch.draw(p, time);
            });
            g.setComposite(old);
        }
        Art.text(g, "Left and right arrows change page", w / 2, h - 26, Art.body(18), Art.MUTED, Art.Align.CENTER);
    }
}
