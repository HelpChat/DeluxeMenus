package com.extendedclip.deluxemenus.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringUtilsTest {

    @Test
    void colorDoesNotParseTags() {
        assertEquals(Component.text("<red>hello"), StringUtils.color("<red>hello"));
    }

    @Test
    void itemTextIsNotItalicByDefault() {
        assertEquals(
                Component.text("Shop", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false),
                StringUtils.colorItemText("<red>Shop", true)
        );
    }

    @Test
    void itemTextKeepsConfiguredItalics() {
        assertEquals(
                Component.text("Shop").decoration(TextDecoration.ITALIC, true),
                StringUtils.colorItemText("<italic>Shop", true)
        );
    }

    @Test
    void itemTextLeavesItalicsUnsetWhenNotSuppressed() {
        assertEquals(Component.text("Shop", NamedTextColor.RED), StringUtils.colorItemText("<red>Shop", false));
    }
}
