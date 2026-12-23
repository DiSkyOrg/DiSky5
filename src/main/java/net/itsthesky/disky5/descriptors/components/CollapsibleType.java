package net.itsthesky.disky5.descriptors.components;

import net.itsthesky.disky5.annotations.DirectAdder;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.CollapsibleBuilder;
import net.itsthesky.disky5.api.components.CollapsibleItemBuilder;
import net.itsthesky.disky5.api.components.DirectAdds;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SkriptType(name = "collapsible", jda = CollapsibleBuilder.class, parent = ComponentType.class)
@Documentation(
    name = "Collapsible",
    description = {"A components V2 list of up to 10 items the user expands or collapses. It goes in a container or "
        + "straight on a message.",
        "A message carrying one can have no content and no embed."},
    since = "5.0.0-b2")
public final class CollapsibleType {

    private CollapsibleType() {}

    @New("[a] new collapsible [with [the] item[s] %-collapsibleitems%]")
    @Documentation(
        name = "New Collapsible",
        description = "Creates a collapsible, optionally filled with items.",
        examples = {"set {_c} to a new collapsible with items {_rules} and {_faq}",
            "post {_c} to event-channel"},
        since = "5.0.0-b2")
    public static CollapsibleBuilder newCollapsible(CollapsibleItemBuilder @Nullable [] items) {
        CollapsibleBuilder collapsible = new CollapsibleBuilder();
        if (items != null)
            for (CollapsibleItemBuilder item : items)
                collapsible.add(item);
        return collapsible;
    }

    @DirectAdder
    public static void add(CollapsibleBuilder collapsible, Object value) {
        collapsible.add(DirectAdds.typed(value, CollapsibleItemBuilder.class, "a collapsible"));
    }

    @Property("collapsible items")
    @Documentation(
        name = "Collapsible Items",
        description = "The items of a collapsible, in display order. Each one is copied when it is added.",
        examples = {"add {_item} to collapsible items of {_collapsible}"},
        since = "5.0.0-b2")
    public static List<CollapsibleItemBuilder> collapsibleItems(CollapsibleBuilder collapsible) {
        return collapsible.items().stream().map(CollapsibleItemBuilder::from).toList();
    }

    @Property.Setter("collapsible items")
    public static void setCollapsibleItems(CollapsibleBuilder collapsible, CollapsibleItemBuilder[] items) {
        collapsible.items().clear();
        for (CollapsibleItemBuilder item : items)
            collapsible.add(item);
    }

    @Property.Adder("collapsible items")
    public static void addCollapsibleItem(CollapsibleBuilder collapsible, CollapsibleItemBuilder item) {
        collapsible.add(item);
    }
}
