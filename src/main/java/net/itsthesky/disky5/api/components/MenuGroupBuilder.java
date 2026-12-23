package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.menu.MenuActionItem;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenuGroup;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class MenuGroupBuilder {

    private @Nullable String label;
    private final List<MenuActionItem> items = new ArrayList<>();

    public static MenuGroupBuilder from(OverflowMenuGroup group) {
        MenuGroupBuilder b = new MenuGroupBuilder();
        b.label = group.getLabel();
        group.getComponents().forEach(c -> {
            if (c instanceof MenuActionItem item) b.items.add(item);
        });
        return b;
    }

    public void add(MenuItemBuilder item) {
        if (items.size() >= OverflowMenuGroup.MAX_COMPONENTS)
            throw new IllegalStateException("a menu group holds at most " + OverflowMenuGroup.MAX_COMPONENTS + " items");
        items.add(item.buildWithId());
    }

    public OverflowMenuGroup build() {
        if (items.isEmpty())
            throw new IllegalStateException("this menu group is empty");
        return OverflowMenuGroup.of(label, items);
    }

    public @Nullable String label() { return label; }
    public void label(@Nullable String label) { this.label = label; }
    public List<MenuActionItem> items() { return items; }

    @Override
    public String toString() {
        return "menu group of " + items.size() + " item(s)";
    }
}
