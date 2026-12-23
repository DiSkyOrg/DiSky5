package net.itsthesky.disky5.command;

import net.itsthesky.disky5.core.Bot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

final class DebugReport {

    private static final Pattern WEBHOOK = Pattern.compile(
        "https?://[\\w.-]*discord(?:app)?\\.com/api(?:/v\\d+)?/webhooks/[^\\s\"']+", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOKEN = Pattern.compile("[\\w-]{23,}\\.[\\w-]{6,7}\\.[\\w-]{27,}");

    private final StringBuilder text = new StringBuilder("DiSky debug report\n");
    private final List<String> secrets = new ArrayList<>();

    DebugReport section(String title, Collection<String> lines) {
        text.append("\n== ").append(title).append('\n');
        if (lines.isEmpty())
            text.append("none\n");
        lines.forEach(line -> text.append(line).append('\n'));
        return this;
    }

    DebugReport bots(Collection<Bot> bots) {
        List<String> lines = new ArrayList<>();
        for (Bot bot : BotDescriptions.sorted(bots)) {
            if (bot.getToken() != null && !bot.getToken().isBlank())
                secrets.add(bot.getToken());
            if (!lines.isEmpty())
                lines.add("");
            lines.addAll(BotDescriptions.details(bot));
        }
        return section("Bots", lines);
    }

    /** Scrubbed as a whole: a bot name or a plugin version is free text a script or a plugin chose. */
    String render() {
        String report = text.toString();
        for (String secret : secrets)
            report = report.replace(secret, "<token>");
        report = WEBHOOK.matcher(report).replaceAll("<webhook url>");
        return TOKEN.matcher(report).replaceAll("<token>");
    }
}
