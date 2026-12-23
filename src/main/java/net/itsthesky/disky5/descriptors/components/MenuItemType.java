package net.itsthesky.disky5.descriptors.components;

import net.dv8tion.jda.api.components.menu.MenuActionItem;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.Emojis;
import net.itsthesky.disky5.api.components.MenuItemBuilder;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "menuitem", jda = MenuItemBuilder.class, parent = ComponentType.class)
@Documentation(
    name = "Menu Item",
    description = {"One entry of an overflow menu. A default or danger item carries an id you get back in "
        + "'on menu item click'; a link item opens a url instead and never fires an event."},
    since = "5.0.0-b2")
public final class MenuItemType {

    private MenuItemType() {}

    @New("[a] new [%-menuitemstyle%] menu item [with] [the] id %string% (named|labeled|with [the] label) %string% [with [the] description %-string%] [with [the] emoji %-emote/string%]")
    @Documentation(
        name = "New Menu Item",
        description = "Creates an overflow menu item (default or danger) with the id you will read back as "
            + "'clicked id' when it is clicked.",
        examples = {"set {_i} to a new menu item with id \"edit\" named \"Edit\" with emoji \"✏️\"",
            "set {_i} to a new danger menu item with id \"delete\" named \"Delete\" with description \"This cannot be undone\"",
            "add {_i} to {_menu}"},
        since = "5.0.0-b2")
    public static MenuItemBuilder newMenuItem(@Nullable MenuActionItem.Style style, String id, String label,
                                              @Nullable String description, @Nullable Object emoji) {
        if (style == MenuActionItem.Style.LINK)
            throw new IllegalArgumentException("a link menu item has no id; use 'a new link menu item with url' instead");
        MenuItemBuilder item = new MenuItemBuilder(style == null ? MenuActionItem.Style.DEFAULT : style);
        item.id(id);
        item.label(label);
        item.description(description);
        item.emoji(Emojis.from(emoji));
        return item;
    }

    @New("[a] new link menu item [with] [the] url %string% (named|labeled|with [the] label) %string% [with [the] description %-string%] [with [the] emoji %-emote/string%]")
    @Documentation(
        name = "New Link Menu Item",
        description = "Creates an overflow menu item that opens a url when clicked.",
        examples = {"add a new link menu item with url \"https://disky.me\" named \"Docs\" to {_menu}"},
        since = "5.0.0-b2")
    public static MenuItemBuilder newLinkMenuItem(String url, String label, @Nullable String description,
                                                  @Nullable Object emoji) {
        MenuItemBuilder item = new MenuItemBuilder(MenuActionItem.Style.LINK);
        item.url(url);
        item.label(label);
        item.description(description);
        item.emoji(Emojis.from(emoji));
        return item;
    }

    @Property("label")
    public static @Nullable String label(MenuItemBuilder item) {
        return item.label();
    }

    @Property.Setter("label")
    public static void setLabel(MenuItemBuilder item, @Nullable String value) {
        item.label(value);
    }

    @Property("description")
    public static @Nullable String description(MenuItemBuilder item) {
        return item.description();
    }

    @Property.Setter("description")
    public static void setDescription(MenuItemBuilder item, @Nullable String value) {
        item.description(value);
    }

    @Property("custom id")
    public static @Nullable String customId(MenuItemBuilder item) {
        return item.id();
    }

    @Property.Setter("custom id")
    public static void setCustomId(MenuItemBuilder item, @Nullable String value) {
        item.id(value);
    }

    @Property("url")
    public static @Nullable String url(MenuItemBuilder item) {
        return item.url();
    }

    @Property.Setter("url")
    public static void setUrl(MenuItemBuilder item, @Nullable String value) {
        item.url(value);
        if (value != null) item.style(MenuActionItem.Style.LINK);
    }

    @Property("emoji")
    public static @Nullable String emoji(MenuItemBuilder item) {
        return item.emoji() == null ? null : item.emoji().getFormatted();
    }

    @Property.Setter("emoji")
    public static void setEmoji(MenuItemBuilder item, @Nullable Object value) {
        item.emoji(Emojis.from(value));
    }

    @Property(value = "style", shared = true)
    public static MenuActionItem.Style style(MenuItemBuilder item) {
        return item.style();
    }

    @Property.Setter(value = "style", shared = true)
    public static void setStyle(MenuItemBuilder item, MenuActionItem.Style value) {
        item.style(value);
    }

    @Property("disabled")
    public static Boolean disabled(MenuItemBuilder item) {
        return item.disabled();
    }

    @Property.Setter("disabled")
    public static void setDisabled(MenuItemBuilder item, Boolean value) {
        item.disabled(Boolean.TRUE.equals(value));
    }
}
