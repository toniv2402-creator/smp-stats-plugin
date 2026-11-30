package de.smp.stats.model;

/**
 * Die verfuegbaren Tags/Raenge. Die Reihenfolge hier (ordinal) bestimmt
 * NICHT zwingend die Sortierung im Spiel - die Sortierung in der Tab-Liste
 * wird ueber Team-Namen in SmpScoreboard gesteuert. Diese Reihenfolge wird
 * aber als Fallback (z.B. fuer /setrank Vorschlaege) verwendet.
 */
public enum Rank {
    OWNER,
    ADMIN,
    DEV,
    FAMOUS,
    MEDIA,
    PLAYER;

    public static Rank fromString(String input) {
        if (input == null) {
            return null;
        }
        try {
            return Rank.valueOf(input.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
