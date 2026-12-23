package net.itsthesky.disky5.processor.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class Patterns {

    private Patterns() {}

    private static final String DISCORD = "discord ";
    private static final String NEW = "[a] new ";
    private static final Set<String> PROPERTY_NAMES = new HashSet<>();

    public static void reset() {
        PROPERTY_NAMES.clear();
    }

    public static void declare(Collection<String> propertyNames) {
        PROPERTY_NAMES.addAll(propertyNames);
    }

    // 'attachments' (message builder) and 'discord attachments' (message) are two different properties: an
    // optional prefix on the first would swallow the second on every untyped variable.
    public static String property(String name) {
        return name.startsWith(DISCORD) || PROPERTY_NAMES.contains(DISCORD + name) ? name : "[discord] " + name;
    }

    // At least one of 'a' and 'new' stays required: a bare 'container' or 'separator' is too ambiguous.
    public static String factory(String pattern) {
        return pattern.startsWith(NEW) ? "(a|an|[a] new) " + pattern.substring(NEW.length()) : pattern;
    }
}
