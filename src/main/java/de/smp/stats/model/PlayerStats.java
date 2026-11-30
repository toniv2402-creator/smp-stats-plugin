package de.smp.stats.model;

import java.util.UUID;

/**
 * Haelt alle gespeicherten Werte eines Spielers im Arbeitsspeicher.
 * Wird von StatsManager aus/nach YAML geladen bzw. gespeichert.
 */
public class PlayerStats {

    private final UUID uuid;
    private String name;

    private Rank rank = Rank.PLAYER;
    private int kills = 0;
    private int deaths = 0;
    private long money = 0;
    private long saft = 0;
    private int keys = 0;

    /** null/leer = kein Clan -> "???" wird angezeigt. Das richtige Clan-System kommt spaeter. */
    private String clanTag = "";

    /** Unix-Millis, wann dieser Spieler zuletzt einen Keyall-Key bekommen hat. */
    private long lastKeyTimestamp = System.currentTimeMillis();

    public PlayerStats(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Rank getRank() {
        return rank;
    }

    public void setRank(Rank rank) {
        this.rank = rank == null ? Rank.PLAYER : rank;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        this.kills++;
    }

    public int getDeaths() {
        return deaths;
    }

    public void addDeath() {
        this.deaths++;
    }

    public long getMoney() {
        return money;
    }

    public void setMoney(long money) {
        this.money = Math.max(0, money);
    }

    public void addMoney(long amount) {
        setMoney(this.money + amount);
    }

    public void removeMoney(long amount) {
        setMoney(this.money - amount);
    }

    public long getSaft() {
        return saft;
    }

    public void setSaft(long saft) {
        this.saft = Math.max(0, saft);
    }

    public void addSaft(long amount) {
        setSaft(this.saft + amount);
    }

    public void removeSaft(long amount) {
        setSaft(this.saft - amount);
    }

    public int getKeys() {
        return keys;
    }

    public void addKey() {
        this.keys++;
    }

    public String getClanTag() {
        return clanTag;
    }

    public void setClanTag(String clanTag) {
        this.clanTag = clanTag == null ? "" : clanTag;
    }

    public boolean hasClan() {
        return clanTag != null && !clanTag.isBlank();
    }

    public long getLastKeyTimestamp() {
        return lastKeyTimestamp;
    }

    public void setLastKeyTimestamp(long lastKeyTimestamp) {
        this.lastKeyTimestamp = lastKeyTimestamp;
    }
}
