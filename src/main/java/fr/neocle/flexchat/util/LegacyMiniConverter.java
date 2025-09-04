package fr.neocle.flexchat.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LegacyMiniConverter {

    private static final Pattern HTML_COLOR_BLOCK = Pattern.compile("<color=(#[0-9A-Fa-f]{6})>(.*?)</color>", Pattern.DOTALL);
    private static final Pattern LEGACY_HEX = Pattern.compile("(?i)&#([0-9a-f]{6})");
    private static final Pattern LEGACY_SIMPLE = Pattern.compile("(?i)&([0-9a-fk-or])");

    private LegacyMiniConverter() {}

    public static String convertAll(String input, boolean allowFormatting) {
        if (input == null || input.isEmpty()) return "";

        String migrated = migrateHtmlBlocks(input);

        if (allowFormatting) {
            migrated = convertLegacyHex(migrated);
            migrated = convertLegacyCodes(migrated);
        }
        return migrated;
    }

    private static String migrateHtmlBlocks(String input) {
        Matcher m = HTML_COLOR_BLOCK.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String hex = m.group(1);
            String inner = m.group(2);
            String replacement = "<" + hex + ">" + inner + "</" + hex + ">";
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String convertLegacyHex(String input) {
        Matcher m = LEGACY_HEX.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String hex = m.group(1);
            String replacement = "<#" + hex.toLowerCase(Locale.ROOT) + ">";
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String convertLegacyCodes(String input) {
        Matcher m = LEGACY_SIMPLE.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            char code = Character.toLowerCase(m.group(1).charAt(0));
            String replacement = mapCodeToMini(code);
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String mapCodeToMini(char c) {
        return switch (c) {
            case '0' -> "<reset><black>";
            case '1' -> "<reset><dark_blue>";
            case '2' -> "<reset><dark_green>";
            case '3' -> "<reset><dark_aqua>";
            case '4' -> "<reset><dark_red>";
            case '5' -> "<reset><dark_purple>";
            case '6' -> "<reset><gold>";
            case '7' -> "<reset><gray>";
            case '8' -> "<reset><dark_gray>";
            case '9' -> "<reset><blue>";
            case 'a' -> "<reset><green>";
            case 'b' -> "<reset><aqua>";
            case 'c' -> "<reset><red>";
            case 'd' -> "<reset><light_purple>";
            case 'e' -> "<reset><yellow>";
            case 'f' -> "<reset><white>";
            case 'l' -> "<bold>";
            case 'n' -> "<underlined>";
            case 'o' -> "<italic>";
            case 'm' -> "<strikethrough>";
            case 'k' -> "<obfuscated>";
            case 'r' -> "<reset>";
            default -> "";
        };
    }
}