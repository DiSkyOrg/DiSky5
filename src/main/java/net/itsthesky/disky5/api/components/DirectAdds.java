package net.itsthesky.disky5.api.components;

import net.itsthesky.disky5.core.Conversions;

public final class DirectAdds {

    private DirectAdds() {}

    public static ComponentBuilder<?> component(Object value, String target) {
        if (value instanceof ComponentBuilder<?> component)
            return component;
        if (value instanceof String text)
            return new TextDisplayBuilder(text);
        throw refused(value, target);
    }

    public static <T> T typed(Object value, Class<T> type, String target) {
        if (type.isInstance(value))
            return type.cast(value);
        throw refused(value, target);
    }

    public static IllegalArgumentException refused(Object value, String target) {
        return new IllegalArgumentException("'" + Conversions.display(value) + "' cannot be added to " + target);
    }
}
