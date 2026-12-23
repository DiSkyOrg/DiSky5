package net.itsthesky.disky5.command;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public record CommandInput(Sub sub, String argument) {

    public enum Sub {
        HELP("help", "Show this help."),
        INFO("info", "Versions, syntax count and bots."),
        BOTS("bots", "List the loaded bots."),
        BOT("bot <name>", "Details about one bot."),
        RELOAD("reload", "Reload config.yml."),
        DEBUG("debug", "Write a debug report to plugins/DiSky/debug.txt."),
        UNKNOWN("", "");

        private final String usage;
        private final String description;

        Sub(String usage, String description) {
            this.usage = usage;
            this.description = description;
        }

        public String usage() {
            return usage;
        }

        public String description() {
            return description;
        }

        public String label() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static CommandInput parse(String[] args) {
        if (args.length == 0 || args[0].isEmpty())
            return new CommandInput(Sub.HELP, "");
        String argument = String.join(" ", Arrays.asList(args).subList(1, args.length)).strip();
        for (Sub sub : Sub.values())
            if (sub != Sub.UNKNOWN && sub.label().equalsIgnoreCase(args[0]))
                return new CommandInput(sub, argument);
        return new CommandInput(Sub.UNKNOWN, args[0]);
    }

    public static List<String> complete(String[] args, Collection<String> botNames) {
        if (args.length <= 1) {
            String typed = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
            return Arrays.stream(Sub.values()).filter(sub -> sub != Sub.UNKNOWN).map(Sub::label)
                .filter(label -> label.startsWith(typed)).toList();
        }
        if (!args[0].equalsIgnoreCase(Sub.BOT.label()))
            return List.of();
        // Bot names may hold spaces, but Bukkit only replaces the last word: suggest the rest of the name from there.
        String typed = String.join(" ", Arrays.asList(args).subList(1, args.length));
        int from = typed.length() - args[args.length - 1].length();
        return botNames.stream()
            .filter(name -> name.regionMatches(true, 0, typed, 0, typed.length()))
            .map(name -> name.substring(from))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
    }
}
