package de.smp.stats.util;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

/**
 * Kleine Helfer rund um Text/Farben. Config-Strings nutzen das bekannte
 * "&6&l" Format (inkl. Emojis, die man einfach direkt in die config.yml
 * schreiben kann), das hier in ein Adventure-Component umgewandelt wird.
 */
public final class Text {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    /** Font-Key des Resourcepack-Fonts mit den Scoreboard-Icons (siehe assets/smp/font/icons.json). */
    private static final Key ICON_FONT = Key.key("smp", "icons");

    /** Private-Use-Area Bereich, in dem alle Icon-/Hintergrund-Zeichen des Resourcepacks liegen. */
    private static final char PUA_START = '';
    private static final char PUA_END = '';

    private Text() {
    }

    public static Component parse(String raw) {
        if (raw == null) {
            return Component.empty();
        }
        return LEGACY.deserialize(raw);
    }

    /**
     * Wie {@link #parse(String)}, erkennt zusaetzlich Icon-Zeichen aus dem Resourcepack
     * (Private-Use-Area, siehe PUA_START/PUA_END) und taggt genau diese Zeichen mit dem
     * custom Icon-Font, OHNE ihnen eine Textfarbe mitzugeben - so behaelt das PNG-Icon
     * seine eigenen Farben, waehrend der Rest der Zeile ganz normal ueber &-Farbcodes
     * eingefaerbt wird. Wenn der String keine Icon-Zeichen enthaelt, verhaelt sich das
     * genau wie parse(String).
     */
    public static Component parseWithIcons(String raw) {
        if (raw == null) {
            return Component.empty();
        }
        if (!containsIcon(raw)) {
            return LEGACY.deserialize(raw);
        }

        List<Component> children = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= PUA_START && c <= PUA_END) {
                if (buffer.length() > 0) {
                    children.add(LEGACY.deserialize(buffer.toString()));
                    buffer.setLength(0);
                }
                children.add(Component.text(String.valueOf(c)).font(ICON_FONT));
            } else {
                buffer.append(c);
            }
        }
        if (buffer.length() > 0) {
            children.add(LEGACY.deserialize(buffer.toString()));
        }

        return Component.empty().children(children);
    }

    private static boolean containsIcon(String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= PUA_START && c <= PUA_END) {
                return true;
            }
        }
        return false;
    }

    public static String replace(String raw, String placeholder, String value) {
        if (raw == null) {
            return "";
        }
        return raw.replace(placeholder, value);
    }
}
