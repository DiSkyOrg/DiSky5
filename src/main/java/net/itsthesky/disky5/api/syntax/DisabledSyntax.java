package net.itsthesky.disky5.api.syntax;

import net.itsthesky.disky5.core.DiSkyConfig;
import org.skriptlang.skript.registration.SyntaxRegistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

public final class DisabledSyntax {

    private DisabledSyntax() {}

    private static volatile Resolution applied = new Resolution(Set.of(), List.of(), List.of());

    public record Resolution(Set<String> elements, List<String> references, List<String> warnings) {}

    public static Resolution applied() {
        return applied;
    }

    public static void apply(List<String> references, SyntaxRegistry skript, DiSkySyntaxRegistry disky, Logger logger) {
        if (references.isEmpty())
            return;
        Resolution resolution = resolve(references, disky.snapshot("", ""));
        resolution.warnings().forEach(warning -> logger.warning("config.yml: " + warning));

        Set<String> missing = new LinkedHashSet<>(resolution.elements());
        for (var info : List.copyOf(skript.elements())) {
            String element = info.type().getName();
            if (!resolution.elements().contains(element))
                continue;
            skript.unregister(info);
            missing.remove(element);
            DiSkyConfig.debug("unregistered " + element);
        }
        missing.forEach(element -> logger.warning("config.yml: nothing to disable for " + element
            + " on this Skript version."));

        disky.removeElements(resolution.elements());
        applied = resolution;
        if (!resolution.references().isEmpty())
            logger.info("Disabled by config.yml: " + String.join(", ", resolution.references()));
    }

    public static Resolution resolve(List<String> references, SyntaxManifest manifest) {
        Map<String, List<SyntaxInfo>> index = index(manifest);
        Map<String, Set<String>> owners = new LinkedHashMap<>();
        index.forEach((reference, syntaxes) -> {
            for (SyntaxInfo syntax : syntaxes)
                if (syntax.element() != null)
                    owners.computeIfAbsent(syntax.element(), k -> new LinkedHashSet<>()).add(reference);
        });

        List<String> warnings = new ArrayList<>();
        Map<String, List<String>> matches = new LinkedHashMap<>();
        Set<String> selected = new LinkedHashSet<>();
        for (String raw : references) {
            List<String> found = match(raw.trim().toLowerCase(Locale.ROOT), index.keySet());
            if (found.isEmpty()) {
                warnings.add(unknown(raw, index.keySet()));
                continue;
            }
            matches.put(raw.trim(), found);
            selected.addAll(found);
        }

        Set<String> elements = new LinkedHashSet<>();
        List<String> disabled = new ArrayList<>();
        matches.forEach((raw, found) -> {
            boolean any = false;
            for (String reference : found) {
                for (SyntaxInfo syntax : index.get(reference)) {
                    String element = syntax.element();
                    if (element == null) {
                        warnings.add("'" + raw + "' cannot be disabled: Skript itself owns the '" + syntax.name()
                            + "' property and DiSky only adds types to it.");
                    } else if (selected.containsAll(owners.get(element))) {
                        elements.add(element);
                        any = true;
                    } else {
                        warnings.add(shared(raw, syntax.name(), owners.get(element)));
                    }
                }
            }
            if (any)
                disabled.add(raw);
        });
        return new Resolution(elements, disabled, warnings.stream().distinct().toList());
    }

    private static Map<String, List<SyntaxInfo>> index(SyntaxManifest manifest) {
        Map<String, List<SyntaxInfo>> index = new LinkedHashMap<>();
        for (EntityInfo entity : manifest.entities())
            for (SyntaxInfo syntax : entity.syntaxes())
                add(index, entity.id() + "#" + strip(syntax.id(), entity.id() + "-"), syntax);
        for (SyntaxInfo syntax : manifest.core())
            add(index, "core#" + syntax.id(), syntax);
        for (SyntaxInfo event : manifest.events())
            add(index, "events#" + strip(event.id(), "event-"), event);
        return index;
    }

    private static void add(Map<String, List<SyntaxInfo>> index, String reference, SyntaxInfo syntax) {
        index.computeIfAbsent(reference, k -> new ArrayList<>()).add(syntax);
    }

    private static List<String> match(String reference, Set<String> known) {
        int hash = reference.indexOf('#');
        if (hash < 0)
            return List.of();
        String owner = reference.substring(0, hash);
        String syntax = reference.substring(hash + 1);
        if (owner.equals("*"))
            return known.stream()
                .filter(k -> !k.startsWith("core#") && !k.startsWith("events#") && k.endsWith("#" + syntax))
                .toList();
        // The Atlas writes core references both as core#x and core/<section>#x.
        if (owner.startsWith("core/"))
            owner = "core";
        String prefix = owner.equals("events") ? "event-" : owner + "-";
        String direct = owner + "#" + syntax;
        if (known.contains(direct))
            return List.of(direct);
        String stripped = owner + "#" + strip(syntax, prefix);
        return known.contains(stripped) ? List.of(stripped) : List.of();
    }

    private static String shared(String reference, String name, Set<String> owners) {
        String slug = owners.iterator().next();
        slug = slug.substring(slug.indexOf('#'));
        String suffix = slug;
        String entities = String.join(", ", owners.stream().map(o -> o.substring(0, o.indexOf('#'))).toList());
        boolean sameName = owners.stream().allMatch(o -> o.endsWith(suffix));
        return "'" + reference + "' cannot be disabled on its own: '" + name + "' is one syntax shared by "
            + entities + ". " + (sameName
                ? "Use '*" + suffix + "' to disable it for all of them."
                : "To disable it for all of them, list " + String.join(", ", owners) + ".");
    }

    private static String unknown(String reference, Set<String> known) {
        String wanted = reference.trim().toLowerCase(Locale.ROOT);
        if (wanted.indexOf('#') < 0)
            return "'" + reference + "' is not a syntax reference; write it as entity#syntax, core#syntax, "
                + "events#event or *#property.";
        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String candidate : known) {
            int distance = distance(wanted, candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        // A syntax asked on the wrong entity (usually a child of the one declaring it) is a better hint than a typo.
        if (bestDistance > 2) {
            String suffix = wanted.substring(wanted.indexOf('#'));
            best = known.stream().filter(k -> k.endsWith(suffix)).findFirst().orElse(best);
        }
        boolean close = best != null && (bestDistance <= Math.max(3, wanted.length() / 3)
            || best.endsWith(wanted.substring(wanted.indexOf('#'))));
        return "unknown syntax '" + reference + "' in syntax.disabled" + (close ? "; did you mean '" + best + "'?" : ".");
    }

    private static int distance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] row = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++)
            previous[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            row[0] = i;
            for (int j = 1; j <= b.length(); j++)
                row[j] = Math.min(Math.min(row[j - 1], previous[j]) + 1,
                    previous[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] swap = previous;
            previous = row;
            row = swap;
        }
        return previous[b.length()];
    }

    private static String strip(String value, String prefix) {
        return value.startsWith(prefix) ? value.substring(prefix.length()) : value;
    }
}
