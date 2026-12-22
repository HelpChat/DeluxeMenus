package com.extendedclip.deluxemenus.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import org.jetbrains.annotations.NotNull;

/**
 * Parses menu titles, item names and lore, which may mix MiniMessage tags with legacy color codes.
 */
public final class MenuText {

    /**
     * Placeholder values are parsed along with the configured text, so only tags that are safe with any
     * argument are supported. {@code <selector>}, {@code <nbt>} and {@code <hover>} accept values that the
     * server fails to encode, which would disconnect the players viewing the menu. Nested {@code <lang>} tags
     * can expand a short value into millions of characters.
     */
    private static final MiniMessage MINI_MESSAGE = MiniMessage.builder()
            .tags(TagResolver.resolver(
                    StandardTags.color(),
                    StandardTags.decorations(),
                    StandardTags.gradient(),
                    StandardTags.rainbow(),
                    StandardTags.transition(),
                    StandardTags.font(),
                    StandardTags.reset(),
                    StandardTags.keybind()
            ))
            .build();

    /** A section symbol code, or a hex color like '§x§a§a§F§F§0§0', with any backslashes before it. */
    private static final Pattern LEGACY_CODE = Pattern
            .compile("(?<backslashes>\\\\*)§(?:x(?<hex>(?:§[0-9a-f]){6})|(?<code>[0-9a-fk-or]))", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private MenuText() {
        throw new AssertionError("Util classes should not be initialized");
    }

    /**
     * Parses a configured string into a component. Text without any tags gives the same result as
     * {@link StringUtils#color(String)}.
     */
    @NotNull
    public static Component parse(@NotNull final String input) {
        if (input.indexOf('<') == -1) {
            return StringUtils.color(input);
        }

        return MINI_MESSAGE.deserialize(legacyCodesToTags(StringUtils.legacyColor(input)));
    }

    /**
     * Replaces section symbol codes with the matching MiniMessage tags. As in legacy text, a color turns off
     * the decorations set by earlier codes. It leaves other tags open, so a surrounding font still applies.
     */
    @NotNull
    private static String legacyCodesToTags(@NotNull final String input) {
        final Matcher matcher = LEGACY_CODE.matcher(input);
        final StringBuilder builder = new StringBuilder();
        final StringBuilder decorationsOff = new StringBuilder();

        while (matcher.find()) {
            final String hex = matcher.group("hex");
            final String tag = hex != null ? "#" + hex.replace("§", "") : tagName(matcher.group("code").charAt(0));

            // A backslash would escape the new tag, so it has to be escaped itself.
            final StringBuilder replacement = new StringBuilder(matcher.group("backslashes").repeat(2));
            if (TextDecoration.NAMES.value(tag) != null) {
                decorationsOff.append("<!").append(tag).append('>');
            } else {
                replacement.append(decorationsOff);
                decorationsOff.setLength(0);
            }
            replacement.append('<').append(tag).append('>');

            matcher.appendReplacement(builder, Matcher.quoteReplacement(replacement.toString()));
        }

        return matcher.appendTail(builder).toString();
    }

    @NotNull
    private static String tagName(final char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> "black";
            case '1' -> "dark_blue";
            case '2' -> "dark_green";
            case '3' -> "dark_aqua";
            case '4' -> "dark_red";
            case '5' -> "dark_purple";
            case '6' -> "gold";
            case '7' -> "gray";
            case '8' -> "dark_gray";
            case '9' -> "blue";
            case 'a' -> "green";
            case 'b' -> "aqua";
            case 'c' -> "red";
            case 'd' -> "light_purple";
            case 'e' -> "yellow";
            case 'f' -> "white";
            case 'k' -> "obfuscated";
            case 'l' -> "bold";
            case 'm' -> "strikethrough";
            case 'n' -> "underlined";
            case 'o' -> "italic";
            case 'r' -> "reset";
            default -> throw new IllegalArgumentException("Unknown legacy code: " + code);
        };
    }
}
