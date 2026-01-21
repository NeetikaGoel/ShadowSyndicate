package util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static final AtomicInteger playerIdCounter = new AtomicInteger(1);
    private static final AtomicInteger guardIdCounter = new AtomicInteger(1);
    private static final AtomicInteger thiefIdCounter = new AtomicInteger(1);
    private static final AtomicInteger weaponIdCounter = new AtomicInteger(1);

    public static int nextPlayerId() {
        return playerIdCounter.getAndIncrement();
    }

    public static int nextGuardId() {
        return guardIdCounter.getAndIncrement();
    }

    public static int nextThiefId() {
        return thiefIdCounter.getAndIncrement();
    }

    public static int nextWeaponId() {
        return weaponIdCounter.getAndIncrement();
    }

    public static void reset() {
        playerIdCounter.set(1);
        guardIdCounter.set(1);
        thiefIdCounter.set(1);
        weaponIdCounter.set(1);
    }
}