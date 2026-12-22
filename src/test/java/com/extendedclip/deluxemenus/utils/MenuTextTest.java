package com.extendedclip.deluxemenus.utils;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MenuTextTest {

    private static final Key SMALL_FONT = Key.key("content", "small");

    @ParameterizedTest
    @ValueSource(strings = {"", "Shop", "&c&lShop &7(open)", "&#FFB329Orange", "C:\\&aFoo", "§x§F§F§B§3§2§9Orange"})
    void textWithoutTagsMatchesTheLegacyParser(final String input) {
        assertEquals(StringUtils.color(input), MenuText.parse(input));
    }

    @ParameterizedTest
    @ValueSource(chars = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'k', 'l', 'm', 'n', 'o', 'r',
            'A', 'B', 'C', 'D', 'E', 'F', 'K', 'L', 'M', 'N', 'O', 'R'
    })
    void legacyCodesNextToTagsMatchTheLegacyParser(final char code) {
        assertEquals(
                styleOf(StringUtils.color("&" + code + "text"), "text"),
                styleOf(MenuText.parse("<reset>&" + code + "text"), "text")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"<reset>&#FFB329Orange", "<reset>§x§F§F§B§3§2§9Orange", "<#FFB329>Orange"})
    void parsesHexColors(final String input) {
        assertEquals(TextColor.color(0xFFB329), styleOf(MenuText.parse(input), "Orange").color());
    }

    @Test
    void legacyColorEndsEarlierDecorationsButKeepsTheFont() {
        final Component text = MenuText.parse("&c&lX <font:content:small>&aLocked");

        assertEquals(TextDecoration.State.TRUE, styleOf(text, "X").decoration(TextDecoration.BOLD));
        final Style locked = styleOf(text, "Locked");
        assertEquals(NamedTextColor.GREEN, locked.color());
        assertEquals(TextDecoration.State.FALSE, locked.decoration(TextDecoration.BOLD));
        assertEquals(SMALL_FONT, locked.font());
    }

    @Test
    void legacyResetClearsColorDecorationsAndFont() {
        assertEquals(Style.empty(), styleOf(MenuText.parse("&a&l<font:content:small>one&rtwo"), "two"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"C:\\", "C:\\\\", "C:\\\\\\"})
    void backslashesBeforeALegacyCodeStayAsText(final String prefix) {
        final Component text = MenuText.parse("<gray>" + prefix + "&aFoo");

        assertEquals(prefix + "Foo", plain(text));
        assertEquals(NamedTextColor.GREEN, styleOf(text, "Foo").color());
    }

    @Test
    void parsesGradientAndKeybindTags() {
        final Component gradient = MenuText.parse("<gradient:red:blue>ab</gradient>");

        assertEquals(TextColor.color(NamedTextColor.RED), TextColor.color(styleOf(gradient, "a").color()));
        assertEquals(TextColor.color(NamedTextColor.BLUE), TextColor.color(styleOf(gradient, "b").color()));
        assertEquals(Component.keybind("key.jump"), MenuText.parse("<key:key.jump>"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/pay <player> <amount>", "<selector:'@a['>", "<nbt:entity:'@a[':a>", "<score:a:b>",
            "<hover:show_item:foo>x", "<click:open_file:foo>x", "<insertion:foo>x", "<lang:%1$s%1$s:x>", "a<newline>b"
    })
    void unsupportedTagsStayAsText(final String input) {
        assertEquals(Component.text(input), MenuText.parse(input));
    }

    @ParameterizedTest
    @CsvSource({
            "<red>§, §",
            "<red>§z, §z",
            "<red>§x§1§2, §x",
            "<red>&, &",
            "<font:not a key>a, <font:not a key>a",
            "<gradient:nope>a, <gradient:nope>a",
            // The Kelvin sign, which MiniMessage treats as the letter k.
            "<red>§\u212Aa, a"
    })
    void malformedInputDoesNotThrow(final String input, final String expected) {
        assertEquals(expected, plain(MenuText.parse(input)));
    }

    private static String plain(final Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    /** Returns the style that applies to the first text containing {@code content}, including inherited styles. */
    private static Style styleOf(final Component component, final String content) {
        final Style style = findStyle(component, Style.empty(), content);
        assertNotNull(style, () -> "'" + content + "' not found in " + component);
        return style;
    }

    private static Style findStyle(final Component component, final Style inherited, final String content) {
        final Style style = component.style().merge(inherited, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
        if (component instanceof TextComponent text && text.content().contains(content)) return style;

        for (final Component child : component.children()) {
            final Style found = findStyle(child, style, content);
            if (found != null) return found;
        }
        return null;
    }
}
