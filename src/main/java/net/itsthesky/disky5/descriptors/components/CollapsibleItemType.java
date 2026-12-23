package net.itsthesky.disky5.descriptors.components;

import net.dv8tion.jda.api.components.Component;
import net.itsthesky.disky5.annotations.DirectAdder;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.CollapsibleItemBuilder;
import net.itsthesky.disky5.api.components.ComponentBuilder;
import net.itsthesky.disky5.api.components.DirectAdds;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SkriptType(name = "collapsibleitem", jda = CollapsibleItemBuilder.class)
@Documentation(
    name = "Collapsible Item",
    description = "One entry of a collapsible: a label and a description that are always visible, and components "
        + "(text displays, sections, rows, galleries, files, separators) shown once it is expanded.",
    since = "5.0.0-b2")
public final class CollapsibleItemType {

    private CollapsibleItemType() {}

    @New("[a] new collapsible item (named|labeled|titled|with [the] label) %string% [with [the] description %-string%] [with [the] component[s] %-components%]")
    @Documentation(
        name = "New Collapsible Item",
        description = "Creates an item for a collapsible, collapsed by default.",
        examples = {"set {_i} to a new collapsible item named \"Rules\" with description \"Read me first\"",
            "add \"1. Be nice\" to {_i}",
            "add {_i} to {_collapsible}"},
        since = "5.0.0-b2")
    public static CollapsibleItemBuilder newCollapsibleItem(String label, @Nullable String description,
                                                            ComponentBuilder<?> @Nullable [] components) {
        CollapsibleItemBuilder item = new CollapsibleItemBuilder(label);
        item.description(description);
        if (components != null)
            for (ComponentBuilder<?> component : components)
                item.add(component);
        return item;
    }

    @DirectAdder
    public static void add(CollapsibleItemBuilder item, Object value) {
        item.add(DirectAdds.component(value, "a collapsible item"));
    }

    @Property("label")
    public static String label(CollapsibleItemBuilder item) {
        return item.label();
    }

    @Property.Setter("label")
    public static void setLabel(CollapsibleItemBuilder item, String value) {
        item.label(value);
    }

    @Property("description")
    public static @Nullable String description(CollapsibleItemBuilder item) {
        return item.description();
    }

    @Property.Setter("description")
    public static void setDescription(CollapsibleItemBuilder item, @Nullable String value) {
        item.description(value);
    }

    @Property("expanded")
    @Documentation(
        name = "Collapsible Item Expanded",
        description = "Whether the item is open when the message is first shown.",
        examples = {"set expanded of {_item} to true"},
        since = "5.0.0-b2")
    public static Boolean expanded(CollapsibleItemBuilder item) {
        return item.expanded();
    }

    @Property.Setter("expanded")
    public static void setExpanded(CollapsibleItemBuilder item, Boolean value) {
        item.expanded(Boolean.TRUE.equals(value));
    }

    @Property("components")
    public static List<Component> components(CollapsibleItemBuilder item) {
        return List.copyOf(item.components());
    }

    @Property.Setter("components")
    public static void setComponents(CollapsibleItemBuilder item, ComponentBuilder<?>[] components) {
        item.components().clear();
        for (ComponentBuilder<?> component : components)
            item.add(component);
    }

    @Property.Adder("components")
    public static void addComponent(CollapsibleItemBuilder item, ComponentBuilder<?> component) {
        item.add(component);
    }

    @Property.Remover("components")
    public static void removeComponent(CollapsibleItemBuilder item, Number uniqueId) {
        item.components().removeIf(c -> c.getUniqueId() == uniqueId.intValue());
    }
}
