package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.menu.MenuActionItem;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import org.jetbrains.annotations.Nullable;

public final class MenuItemBuilder implements ComponentBuilder<MenuActionItem> {

    private MenuActionItem.Style style;
    private @Nullable String id;
    private @Nullable String url;
    private @Nullable String label;
    private @Nullable String description;
    private @Nullable Emoji emoji;
    private boolean disabled;
    private int uniqueId;

    public MenuItemBuilder(MenuActionItem.Style style) {
        this.style = style;
    }

    public static MenuItemBuilder from(MenuActionItem item) {
        MenuItemBuilder b = new MenuItemBuilder(item.getStyle());
        b.id = item.getCustomId();
        b.url = item.getUrl();
        b.label = item.getLabel();
        b.description = item.getDescription();
        b.emoji = item.getEmoji();
        b.disabled = item.isDisabled();
        b.uniqueId = item.getUniqueId();
        return b;
    }

    @Override
    public MenuActionItem build() {
        boolean link = style == MenuActionItem.Style.LINK;
        String target = link ? url : id;
        if (target == null || target.isBlank())
            throw new IllegalStateException(link ? "a link menu item needs a url" : "a menu item needs an id");
        if (label == null || label.isBlank())
            throw new IllegalStateException("a menu item needs a label");
        return MenuActionItem.of(style, target, label, emoji, description).withDisabled(disabled);
    }

    public MenuActionItem.Style style() { return style; }
    public void style(MenuActionItem.Style style) { this.style = style; }
    public @Nullable String id() { return id; }
    public void id(@Nullable String id) { this.id = id; }
    public @Nullable String url() { return url; }
    public void url(@Nullable String url) { this.url = url; }
    public @Nullable String label() { return label; }
    public void label(@Nullable String label) { this.label = label; }
    public @Nullable String description() { return description; }
    public void description(@Nullable String description) { this.description = description; }
    public @Nullable Emoji emoji() { return emoji; }
    public void emoji(@Nullable Emoji emoji) { this.emoji = emoji; }
    public boolean disabled() { return disabled; }
    public void disabled(boolean disabled) { this.disabled = disabled; }
    @Override public int uniqueId() { return uniqueId; }
    @Override public void uniqueId(int uniqueId) { this.uniqueId = uniqueId; }

    @Override
    public String toString() {
        return "menu item " + (id != null ? id : url);
    }
}
