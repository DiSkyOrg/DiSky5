package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.overflowmenu.OverflowMenu;
import net.dv8tion.jda.api.components.overflowmenu.OverflowMenuGroup;

import java.util.ArrayList;
import java.util.List;

public final class OverflowMenuBuilder implements RowChildBuilder<OverflowMenu>, SectionAccessoryBuilder<OverflowMenu> {

    private static final int MAX_ITEMS = 8;

    private final List<MenuGroupBuilder> groups = new ArrayList<>();
    private boolean lastGroupIsOpen;
    private int uniqueId;

    public void add(MenuItemBuilder item) {
        requireRoom(1);
        if (!lastGroupIsOpen) {
            addGroup(new MenuGroupBuilder());
            lastGroupIsOpen = true;
        }
        groups.getLast().add(item);
    }

    public void add(MenuGroupBuilder group) {
        requireRoom(group.items().size());
        addGroup(MenuGroupBuilder.from(group.build()));
        lastGroupIsOpen = false;
    }

    private void requireRoom(int added) {
        if (groups.stream().mapToInt(g -> g.items().size()).sum() + added > MAX_ITEMS)
            throw new IllegalStateException("an overflow menu holds at most " + MAX_ITEMS + " items, across all its groups");
    }

    private void addGroup(MenuGroupBuilder group) {
        if (groups.size() >= OverflowMenu.MAX_GROUPS)
            throw new IllegalStateException("an overflow menu holds at most " + OverflowMenu.MAX_GROUPS + " groups");
        groups.add(group);
    }

    public void clear() {
        groups.clear();
        lastGroupIsOpen = false;
    }

    @Override
    public OverflowMenu build() {
        if (groups.isEmpty())
            throw new IllegalStateException("this overflow menu is empty");
        List<OverflowMenuGroup> built = groups.stream().map(MenuGroupBuilder::build).toList();
        return OverflowMenu.of(built);
    }

    public List<MenuGroupBuilder> groups() { return groups; }
    @Override public int uniqueId() { return uniqueId; }
    @Override public void uniqueId(int uniqueId) { this.uniqueId = uniqueId; }

    @Override
    public String toString() {
        return "overflow menu of " + groups.size() + " group(s)";
    }
}
