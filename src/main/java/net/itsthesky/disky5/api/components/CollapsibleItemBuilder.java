package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.collapsible.CollapsibleItem;
import net.dv8tion.jda.api.components.collapsible.CollapsibleItemChildComponent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class CollapsibleItemBuilder {

    private String label;
    private @Nullable String description;
    private boolean expanded;
    private final List<CollapsibleItemChildComponent> components = new ArrayList<>();

    public CollapsibleItemBuilder(String label) {
        this.label = label;
    }

    public static CollapsibleItemBuilder from(CollapsibleItem item) {
        CollapsibleItemBuilder b = new CollapsibleItemBuilder(item.getLabel());
        b.description = item.getDescription();
        b.expanded = item.isExpanded();
        b.components.addAll(item.getComponents());
        return b;
    }

    public void add(ComponentBuilder<?> child) {
        if (child instanceof RowChildBuilder<?> rowChild) {
            RowBuilder row = new RowBuilder();
            row.add(rowChild.buildWithId());
            components.add(row.build());
            return;
        }
        if (!(child instanceof CollapsibleChildBuilder<?> collapsibleChild))
            throw new IllegalArgumentException("a " + child + " cannot go in a collapsible item");
        components.add(collapsibleChild.buildWithId());
    }

    public CollapsibleItem build() {
        if (components.isEmpty())
            throw new IllegalStateException("the collapsible item '" + label + "' is empty");
        return CollapsibleItem.of(label, description, expanded, components);
    }

    public String label() { return label; }
    public void label(String label) { this.label = label; }
    public @Nullable String description() { return description; }
    public void description(@Nullable String description) { this.description = description; }
    public boolean expanded() { return expanded; }
    public void expanded(boolean expanded) { this.expanded = expanded; }
    public List<CollapsibleItemChildComponent> components() { return components; }

    @Override
    public String toString() {
        return "collapsible item " + label;
    }
}
