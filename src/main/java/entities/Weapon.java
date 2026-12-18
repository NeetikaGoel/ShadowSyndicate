package entities;

public class Weapon {
    private String name;
    private int effectiveness;

    public Weapon(String name, int effectiveness) {
        this.name = name;
        this.effectiveness = effectiveness;
    }

    // Copy constructor
    public Weapon(Weapon other) {
        if (other != null) {
            this.name = other.name;
            this.effectiveness = other.effectiveness;
        }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getEffectiveness() { return effectiveness; }
    public void setEffectiveness(int effectiveness) { 
        // Clamp between 0 and 100 for consistent UI progress bars
        this.effectiveness = Math.min(100, Math.max(0, effectiveness)); 
    }

    public boolean isUsable() {
        return effectiveness > 0;
    }

    @Override
    public String toString() {
        return name + " [Effectiveness: " + effectiveness + "]";
    }
}