package net.itsthesky.disky5.core;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.logging.Logger;

public record DiSkyConfig(Set<Integer> ignoredCodes, boolean stacktrace, List<String> disabledSyntax,
                          boolean collisionWarnings, boolean readableToken, int shutdownTimeout,
                          boolean debug) {

    public static final DiSkyConfig DEFAULTS = new DiSkyConfig(Set.of(), true, List.of(), true, true, 5, false);

    private static final int MAX_SHUTDOWN_TIMEOUT = 300;
    private static final Logger LOGGER = Logger.getLogger("DiSky");

    private static volatile DiSkyConfig current = DEFAULTS;

    public static DiSkyConfig get() {
        return current;
    }

    public static void set(DiSkyConfig config) {
        current = config;
    }

    public static void debug(String message) {
        if (current.debug)
            LOGGER.info("[DiSky] [debug] " + message);
    }

    public static void load(Path file, String defaultContent, Consumer<String> warn) {
        DiSkyConfig read = read(file, defaultContent, warn);
        current = read == null ? DEFAULTS : read;
    }

    public record Reload(List<String> changed, List<String> needRestart) {}

    /** Null when the file cannot be read, in which case the running configuration is kept. */
    public static @Nullable Reload reload(Path file, String defaultContent, Consumer<String> warn) {
        DiSkyConfig read = read(file, defaultContent, warn);
        if (read == null)
            return null;
        DiSkyConfig previous = current;
        List<String> changed = previous.changedKeys(read);
        current = new DiSkyConfig(read.ignoredCodes, read.stacktrace, previous.disabledSyntax,
            previous.collisionWarnings, previous.readableToken, read.shutdownTimeout, read.debug);
        return new Reload(changed, changed.stream().filter(key -> key.startsWith("syntax.")).toList());
    }

    static @Nullable DiSkyConfig read(Path file, String defaultContent, Consumer<String> warn) {
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.toAbsolutePath().getParent());
                Files.writeString(file, defaultContent);
            }
            yaml.loadFromString(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            warn.accept("Cannot read " + file + " (" + ex + "); it was left untouched.");
            return null;
        } catch (InvalidConfigurationException ex) {
            warn.accept(file.getFileName() + " is not valid YAML; it was left untouched. Fix it and run "
                + "'/disky reload'. " + ex.getMessage());
            return null;
        }

        Reader reader = new Reader(yaml, warn);
        reader.unknownKeys("errors", "ignored-codes", "stacktrace");
        reader.unknownKeys("syntax", "disabled", "collision-warnings", "readable-token");
        reader.unknownKeys("bots", "shutdown-timeout");
        if (yaml.contains("ignored-codes"))
            warn.accept("'ignored-codes' is a DiSky 4 key; move it to 'errors.ignored-codes'.");

        return new DiSkyConfig(
            reader.codes("errors.ignored-codes"),
            reader.flag("errors.stacktrace", DEFAULTS.stacktrace),
            reader.strings("syntax.disabled"),
            reader.flag("syntax.collision-warnings", DEFAULTS.collisionWarnings),
            reader.flag("syntax.readable-token", DEFAULTS.readableToken),
            reader.seconds("bots.shutdown-timeout", DEFAULTS.shutdownTimeout),
            reader.flag("debug", DEFAULTS.debug));
    }

    private List<String> changedKeys(DiSkyConfig other) {
        List<String> keys = new ArrayList<>();
        if (!ignoredCodes.equals(other.ignoredCodes)) keys.add("errors.ignored-codes");
        if (stacktrace != other.stacktrace) keys.add("errors.stacktrace");
        if (!disabledSyntax.equals(other.disabledSyntax)) keys.add("syntax.disabled");
        if (collisionWarnings != other.collisionWarnings) keys.add("syntax.collision-warnings");
        if (readableToken != other.readableToken) keys.add("syntax.readable-token");
        if (shutdownTimeout != other.shutdownTimeout) keys.add("bots.shutdown-timeout");
        if (debug != other.debug) keys.add("debug");
        return keys;
    }

    private record Reader(YamlConfiguration yaml, Consumer<String> warn) {

        void unknownKeys(String path, String... known) {
            Object value = yaml.get(path);
            if (value == null)
                return;
            if (!(value instanceof ConfigurationSection section)) {
                invalid(path, value, "a section with the keys " + String.join(", ", known), "the defaults");
                return;
            }
            for (String key : section.getKeys(false))
                if (!List.of(known).contains(key))
                    warn.accept("config.yml: unknown key '" + path + "." + key + "' is ignored (known keys: "
                        + String.join(", ", known) + ").");
        }

        boolean flag(String path, boolean fallback) {
            Object value = yaml.get(path);
            if (value == null)
                return fallback;
            if (value instanceof Boolean flag)
                return flag;
            invalid(path, value, "true or false", fallback);
            return fallback;
        }

        int seconds(String path, int fallback) {
            Object value = yaml.get(path);
            if (value == null)
                return fallback;
            if (value instanceof Integer seconds && seconds >= 0 && seconds <= MAX_SHUTDOWN_TIMEOUT)
                return seconds;
            invalid(path, value, "a whole number of seconds from 0 to " + MAX_SHUTDOWN_TIMEOUT, fallback);
            return fallback;
        }

        List<String> strings(String path) {
            List<?> values = list(path);
            return values.stream().filter(Objects::nonNull).map(value -> value.toString().trim())
                .filter(value -> !value.isEmpty()).toList();
        }

        Set<Integer> codes(String path) {
            Set<Integer> codes = new LinkedHashSet<>();
            for (Object value : list(path)) {
                try {
                    codes.add(Integer.parseInt(String.valueOf(value).trim()));
                } catch (NumberFormatException ex) {
                    invalid(path, value, "a list of Discord error codes such as 50006", "the other entries");
                }
            }
            return Collections.unmodifiableSet(codes);
        }

        private List<?> list(String path) {
            Object value = yaml.get(path);
            if (value == null)
                return List.of();
            if (value instanceof List<?> list)
                return list;
            invalid(path, value, "a list, for example [] or one '- entry' per line", "an empty list");
            return List.of();
        }

        private void invalid(String path, Object value, String expected, Object fallback) {
            Object shown = value instanceof ConfigurationSection ? "a section" : "'" + value + "'";
            warn.accept("config.yml: '" + path + "' is " + shown + " but must be " + expected
                + "; using " + fallback + ".");
        }
    }
}
