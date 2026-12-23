package net.itsthesky.disky5.descriptors.components;

import net.itsthesky.disky5.annotations.DirectAdder;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.DirectAdds;
import net.itsthesky.disky5.api.components.MenuGroupBuilder;
import net.itsthesky.disky5.api.components.MenuItemBuilder;
import net.itsthesky.disky5.api.components.OverflowMenuBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SkriptType(name = "overflow", jda = OverflowMenuBuilder.class, parent = ComponentType.class)
@Documentation(
    name = "Overflow Menu",
    description = {"A small three-dots button that opens a menu of items, 8 at most, optionally sorted in groups. It goes "
        + "in a row next to buttons, or as the accessory of a section.",
        "A message carrying one is a components V2 message: it can have no content and no embed."},
    since = "5.0.0-b2")
public final class OverflowMenuType {

    private OverflowMenuType() {}

    @New("[a] new overflow menu [with [the] item[s] %-menuitems%]")
    @Documentation(
        name = "New Overflow Menu",
        description = "Creates an overflow menu, optionally filled with items. Items added one after the other share "
            + "a group; add menu groups to separate them.",
        examples = {"set {_menu} to a new overflow menu",
            "add a new menu item with id \"edit\" named \"Edit\" to {_menu}",
            "add a new danger menu item with id \"delete\" named \"Delete\" to {_menu}",
            "set accessory of {_section} to {_menu}"},
        since = "5.0.0-b2")
    public static OverflowMenuBuilder newOverflowMenu(MenuItemBuilder @Nullable [] items) {
        OverflowMenuBuilder menu = new OverflowMenuBuilder();
        if (items != null)
            for (MenuItemBuilder item : items)
                menu.add(item);
        return menu;
    }

    @DirectAdder
    public static void add(OverflowMenuBuilder menu, Object value) {
        if (value instanceof MenuGroupBuilder group)
            menu.add(group);
        else
            menu.add(DirectAdds.typed(value, MenuItemBuilder.class, "an overflow menu"));
    }

    @Property("menu groups")
    @Documentation(
        name = "Menu Groups",
        description = "The groups of an overflow menu, in display order. Each one is copied when it is added.",
        examples = {"add {_group} to menu groups of {_menu}"},
        since = "5.0.0-b2")
    public static List<MenuGroupBuilder> menuGroups(OverflowMenuBuilder menu) {
        return List.copyOf(menu.groups());
    }

    @Property.Setter("menu groups")
    public static void setMenuGroups(OverflowMenuBuilder menu, MenuGroupBuilder[] groups) {
        menu.clear();
        for (MenuGroupBuilder group : groups)
            menu.add(group);
    }

    @Property.Adder("menu groups")
    public static void addMenuGroup(OverflowMenuBuilder menu, MenuGroupBuilder group) {
        menu.add(group);
    }
}
