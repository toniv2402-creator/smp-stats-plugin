package de.smp.stats.util;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.Locale;

/**
 * Kuerzt grosse Zahlen (Geld, Saft) in der ueblichen Gaming-Schreibweise ab,
 * z.B. 1000 -> "1K", 1500 -> "1.5K", 2400000 -> "2.4M". Die Suffixe (K/M/B/T)
 * und die Anzahl der Nachkommastellen kommen aus der config.yml
 * ("formats.number-suffixes" / "formats.number-decimal-places") und sind
 * damit komplett anpassbar.
 */
public final class NumberFormatter {

    private NumberFormatter() {
    }

    public static String format(long value, FileConfiguration config) {
        List<String> suffixes = config.getStringList("formats.number-suffixes");
        int decimalPlaces = Math.max(0, config.getInt("formats.number-decimal-places", 1));

        boolean negative = value < 0;
        double amount = Math.abs((double) value);

        if (amount < 1000 || suffixes.isEmpty()) {
            return (negative ? "-" : "") + (long) amount;
        }

        int suffixIndex = -1;
        while (amount >= 1000 && suffixIndex < suffixes.size() - 1) {
            amount /= 1000.0;
            suffixIndex++;
        }

        String pattern = "%." + decimalPlaces + "f";
        String numberPart = String.format(Locale.US, pattern, amount);

        // Rundungsfall abfangen: z.B. 999999 -> 999.999 wird bei 1 Nachkommastelle
        // zu "1000.0" gerundet. Dann einmal weiter in die naechste Groessenordnung rutschen.
        if (suffixIndex < suffixes.size() - 1 && Double.parseDouble(numberPart) >= 1000) {
            amount /= 1000.0;
            suffixIndex++;
            numberPart = String.format(Locale.US, pattern, amount);
        }

        String suffix = suffixes.get(Math.min(suffixIndex, suffixes.size() - 1));

        // Unnoetige ".0" am Ende abschneiden (z.B. "1.0K" -> "1K"), aber "1.5K" bleibt wie es ist.
        if (decimalPlaces > 0) {
            numberPart = numberPart.replaceAll("\\.?0+$", "");
        }

        return (negative ? "-" : "") + numberPart + suffix;
    }
}
