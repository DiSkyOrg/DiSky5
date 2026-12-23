package net.itsthesky.disky5.command;

import net.dv8tion.jda.api.entities.SelfUser;
import net.itsthesky.disky5.core.Bot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

final class BotDescriptions {

    private BotDescriptions() {}

    static List<Bot> sorted(Collection<Bot> bots) {
        return bots.stream()
            .sorted(Comparator.comparing(Bot::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
            .toList();
    }

    static String summary(Bot bot) {
        return bot + " (" + discordName(bot) + "): " + bot.getState().name().toLowerCase()
            + ", ping " + ping(bot) + ", " + bot.getGuildCount() + " guild(s), shards "
            + bot.getRunningShards() + "/" + bot.getShardCount();
    }

    // Built field by field: a token must never reach the console or the debug file.
    static List<String> details(Bot bot) {
        SelfUser self = bot.getSelfUser();
        List<String> lines = new ArrayList<>();
        lines.add("Name: " + bot);
        lines.add("Discord name: " + discordName(bot));
        lines.add("Discord id: " + (self == null ? "unknown" : self.getId()));
        lines.add("State: " + bot.getState().name().toLowerCase());
        lines.add("Gateway ping: " + ping(bot));
        lines.add("Guilds: " + bot.getGuildCount());
        lines.add("Shards running: " + bot.getRunningShards() + " of " + bot.getShardCount());
        lines.add("Intents: " + orNone(bot.getIntents()));
        lines.add("Cache flags: " + orNone(bot.getCacheFlags()));
        lines.add("Member cache policy: " + bot.getMemberCachePolicy());
        lines.add("Compression: " + orNone(bot.getCompression()));
        lines.add("Online status: " + (bot.getOnlineStatus() == null ? "default" : bot.getOnlineStatus().name()));
        return lines;
    }

    private static String discordName(Bot bot) {
        SelfUser self = bot.getSelfUser();
        return self == null ? "not connected yet" : self.getName();
    }

    private static String ping(Bot bot) {
        long ping = bot.getGatewayPing();
        return ping < 0 ? "unknown" : ping + " ms";
    }

    private static String orNone(String value) {
        return value == null || value.isEmpty() ? "none" : value;
    }
}
