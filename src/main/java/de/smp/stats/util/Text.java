package de.smp.stats.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Kleine Helfer rund um Text/Farben. Config-Strings nutzen das bekannte
 * "&6&l" Format (inkl. Emojis, die man einfach direkt in die config.yml
 * schreiben kann), das hier in ein Adventure-Component umgewandelt wird.
 */
public final class Text {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private Text() {
    }

    public static Component parse(String raw) {
        if (raw == null) {
            return Component.empty();
        }
        return LEGACY.deserialize(raw);
    }

    public static String replace(String raw, String placeholder, String value) {
        if (raw == null) {
            return "";
        }
        return raw.replace(placeholder, value);
    }
}
