package game;

import java.util.Map;
import java.util.TreeMap;

/** Campaign progress and settings that outlive a single heist. */
public class PlayerProfile {
    public static final class Record {
        public boolean escaped;
        public boolean ledger;
        public boolean ghost;
        public boolean dare;
        public int bestTurns;
        public int bestPayout;
        public String rank = "";

        public int stars() { return (escaped ? 1 : 0) + (ledger ? 1 : 0) + (ghost ? 1 : 0); }
    }

    private int bank;
    private Map<Integer, Record> records = new TreeMap<>();
    private Map<String, Integer> upgrades = new TreeMap<>();

    public int musicVolume = 60;
    public int effectsVolume = 80;
    public boolean screenShake = true;
    public boolean foresight = false;
    public boolean fullscreen = false;

    public int getBank() { return bank; }

    public Record record(int levelId) {
        Record record = records.get(levelId);
        return record == null ? new Record() : record;
    }

    /** The furthest heist that can be played. -Dshadow.unlock=true opens all of them for a presentation. */
    public int unlockedLevel() {
        if (Boolean.getBoolean("shadow.unlock")) return LevelManager.count();
        int level = 1;
        while (level < LevelManager.count() && record(level).escaped) level++;
        return level;
    }

    public int totalStars() {
        int total = 0;
        for (Record record : records.values()) total += record.stars();
        return total;
    }

    public int ledgerPages() {
        int pages = 0;
        for (Record record : records.values()) if (record.ledger) pages++;
        return pages;
    }

    public int daresWon() {
        int won = 0;
        for (Record record : records.values()) if (record.dare) won++;
        return won;
    }

    public int upgradeLevel(Upgrade upgrade) { return upgrades.getOrDefault(upgrade.name(), 0); }

    public boolean canBuy(Upgrade upgrade) {
        int level = upgradeLevel(upgrade);
        return level < upgrade.maxLevel() && bank >= upgrade.cost(level);
    }

    public boolean buy(Upgrade upgrade) {
        if (!canBuy(upgrade)) return false;
        int level = upgradeLevel(upgrade);
        bank -= upgrade.cost(level);
        upgrades.put(upgrade.name(), level + 1);
        return true;
    }

    /** Records a win. Only improvements over the best payout are banked, so replays reward better play. */
    public int complete(HeistReport report) {
        Record record = record(report.levelId);
        int earned = Math.max(0, report.payout() - record.bestPayout);
        record.escaped = true;
        record.ledger |= report.ledger;
        record.ghost |= report.ghost;
        record.dare |= report.dare;
        if (record.bestTurns == 0 || report.turns < record.bestTurns) record.bestTurns = report.turns;
        if (record.rank.isEmpty() || "SABC".indexOf(report.rank()) < "SABC".indexOf(record.rank)) record.rank = report.rank();
        record.bestPayout = Math.max(record.bestPayout, report.payout());
        records.put(report.levelId, record);
        bank += earned;
        return earned;
    }

    public void resetCampaign() {
        bank = 0;
        records.clear();
        upgrades.clear();
    }

    /** Repairs a profile loaded from an edited or older file. */
    public PlayerProfile sanitize() {
        if (records == null) records = new TreeMap<>();
        if (upgrades == null) upgrades = new TreeMap<>();
        records.values().removeIf(record -> record == null);
        for (Record record : records.values()) if (record.rank == null) record.rank = "";
        for (Upgrade upgrade : Upgrade.values()) {
            Integer level = upgrades.get(upgrade.name());
            if (level != null) upgrades.put(upgrade.name(), Math.max(0, Math.min(upgrade.maxLevel(), level)));
        }
        bank = Math.max(0, bank);
        musicVolume = Math.max(0, Math.min(100, musicVolume));
        effectsVolume = Math.max(0, Math.min(100, effectsVolume));
        return this;
    }
}
