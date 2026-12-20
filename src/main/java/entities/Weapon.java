package entities;

public class Weapon {
    private String name;
    private int effectiveness;

    public Weapon(String name, int effectiveness) {
        this.name = name;
        setEffectiveness(effectiveness);
    }

    public Weapon(Weapon other) {
        this(other.name, other.effectiveness);
    }

    public String getName() { return name; }

    public int getEffectiveness() { return effectiveness; }
    public final void setEffectiveness(int effectiveness) {
        this.effectiveness = Math.min(100, Math.max(0, effectiveness));
    }

    public boolean isUsable() { return effectiveness > 0; }

    @Override
    public String toString() { return name + " [" + effectiveness + "%]"; }
}
