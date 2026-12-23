package net.itsthesky.disky5.descriptors.components;

import net.itsthesky.disky5.annotations.DirectAdder;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.DirectAdds;
import net.itsthesky.disky5.api.components.MenuGroupBuilder;
import net.itsthesky.disky5.api.components.MenuItemBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SkriptType(name = "menugroup", jda = MenuGroupBuilder.class)
@Documentation(
    name = "Menu Group",
    description = "A block of up to 8 items inside an overflow menu, with an optional title above them.",
    since = "5.0.0-b2")
public final class MenuGroupType {

    private MenuGroupType() {}

    @New("[a] new [overflow] menu group [(named|labeled|with [the] label) %-string%] [with [the] item[s] %-menuitems%]")
    @Documentation(
        name = "New Menu Group",
        description = "Creates a group of overflow menu items.",
        examples = {"set {_g} to a new menu group named \"Moderation\" with items {_ban} and {_kick}",
            "add {_g} to {_menu}"},
        since = "5.0.0-b2")
    public static MenuGroupBuilder newMenuGroup(@Nullable String label, MenuItemBuilder @Nullable [] items) {
        MenuGroupBuilder group = new MenuGroupBuilder();
        group.label(label);
        if (items != null)
            for (MenuItemBuilder item : items)
                group.add(item);
        return group;
    }

    @DirectAdder
    public static void add(MenuGroupBuilder group, Object value) {
        group.add(DirectAdds.typed(value, MenuItemBuilder.class, "a menu group"));
    }

    @Property("label")
    public static @Nullable String label(MenuGroupBuilder group) {
        return group.label();
    }

    @Property.Setter("label")
    public static void setLabel(MenuGroupBuilder group, @Nullable String value) {
        group.label(value);
    }

    @Property("menu items")
    @Documentation(
        name = "Menu Items",
        description = "The items of a menu group. Each one is copied when it is added.",
        examples = {"add {_item} to menu items of {_group}"},
        since = "5.0.0-b2")
    public static List<MenuItemBuilder> menuItems(MenuGroupBuilder group) {
        return group.items().stream().map(MenuItemBuilder::from).toList();
    }

    @Property.Setter("menu items")
    public static void setMenuItems(MenuGroupBuilder group, MenuItemBuilder[] items) {
        group.items().clear();
        for (MenuItemBuilder item : items)
            group.add(item);
    }

    @Property.Adder("menu items")
    public static void addMenuItem(MenuGroupBuilder group, MenuItemBuilder item) {
        group.add(item);
    }
}
