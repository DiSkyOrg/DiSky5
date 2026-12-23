package net.itsthesky.disky5.descriptors.enums;

import net.dv8tion.jda.api.components.menu.MenuActionItem;
import net.itsthesky.disky5.annotations.SkriptEnum;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptEnum(name = "menuitemstyle", jda = MenuActionItem.Style.class)
@Documentation(
    name = "Menu Item Style",
    description = "The look of an overflow menu item: default, danger or link.",
    examples = "set {_i} to a new danger menu item with id \"delete\" named \"Delete\"",
    since = "5.0.0-b2")
public final class MenuItemStyleType {
}
