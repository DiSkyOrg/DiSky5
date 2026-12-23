package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.collapsible.Collapsible;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItem;

import java.util.ArrayList;
import java.util.List;

public final class CollapsibleBuilder implements MessageTopLevelBuilder<Collapsible>, ContainerChildBuilder<Collapsible> {

    private final List<CollapsibleItem> items = new ArrayList<>();
    private int uniqueId;

    public void add(CollapsibleItemBuilder item) {
        if (items.size() >= Collapsible.MAX_ITEMS)
            throw new IllegalStateException("a collapsible holds at most " + Collapsible.MAX_ITEMS + " items");
        items.add(item.build());
    }

    @Override
    public Collapsible build() {
        if (items.isEmpty())
            throw new IllegalStateException("this collapsible is empty");
        return Collapsible.of(items);
    }

    public List<CollapsibleItem> items() { return items; }
    @Override public int uniqueId() { return uniqueId; }
    @Override public void uniqueId(int uniqueId) { this.uniqueId = uniqueId; }

    @Override
    public String toString() {
        return "collapsible of " + items.size() + " item(s)";
    }
}
