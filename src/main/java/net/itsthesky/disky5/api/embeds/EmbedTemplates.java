package net.itsthesky.disky5.api.embeds;

import net.dv8tion.jda.api.EmbedBuilder;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EmbedTemplates {

    private record Template(String name, EmbedBuilder embed) {}

    private static final Map<String, Template> TEMPLATES = new ConcurrentHashMap<>();

    private EmbedTemplates() {}

    public static void register(String name, EmbedBuilder embed) {
        if (name.isBlank())
            throw new IllegalArgumentException("an embed template needs a name that is not blank");
        TEMPLATES.put(key(name), new Template(name.strip(), new EmbedBuilder(embed)));
    }

    public static EmbedBuilder create(String name) {
        Template template = TEMPLATES.get(key(name));
        if (template == null)
            throw new IllegalArgumentException("there is no embed template named '" + name + "' (registered: "
                    + (TEMPLATES.isEmpty() ? "none" : String.join(", ", names()))
                    + "); register it with 'register embed template named \"" + name + "\" with {_embed}'");
        return new EmbedBuilder(template.embed());
    }

    public static boolean exists(String name) {
        return TEMPLATES.containsKey(key(name));
    }

    public static void unregister(String name) {
        TEMPLATES.remove(key(name));
    }

    public static List<String> names() {
        return TEMPLATES.values().stream().map(Template::name).sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    private static String key(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }
}
