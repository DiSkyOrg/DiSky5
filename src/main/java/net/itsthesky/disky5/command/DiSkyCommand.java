package net.itsthesky.disky5.command;

import ch.njol.skript.Skript;
import net.dv8tion.jda.api.JDAInfo;
import net.itsthesky.disky5.DiSky5;
import net.itsthesky.disky5.api.syntax.DiSkySyntaxRegistry;
import net.itsthesky.disky5.api.syntax.DisabledSyntax;
import net.itsthesky.disky5.api.syntax.SyntaxCollisionCheck;
import net.itsthesky.disky5.api.syntax.SyntaxManifest;
import net.itsthesky.disky5.core.Bot;
import net.itsthesky.disky5.core.DiSkyConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class DiSkyCommand implements TabExecutor {

    private final DiSky5 plugin;

    public DiSkyCommand(DiSky5 plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
                             String @NotNull [] args) {
        CommandInput input = CommandInput.parse(args);
        switch (input.sub()) {
            case HELP -> help(sender);
            case INFO -> reply(sender, "DiSky", versions());
            case BOTS -> bots(sender);
            case BOT -> bot(sender, input.argument());
            case RELOAD -> reload(sender);
            case DEBUG -> debug(sender);
            case UNKNOWN -> error(sender, "Unknown subcommand '" + input.argument() + "'. Run /disky help.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias,
                                      String @NotNull [] args) {
        return CommandInput.complete(args, DiSky5.getBots().all().stream().map(Bot::toString).toList());
    }

    private void help(CommandSender sender) {
        reply(sender, "DiSky commands", Arrays.stream(CommandInput.Sub.values())
            .filter(sub -> sub != CommandInput.Sub.UNKNOWN)
            .map(sub -> "/disky " + sub.usage() + " - " + sub.description())
            .toList());
    }

    private List<String> versions() {
        SyntaxManifest manifest = DiSkySyntaxRegistry.INSTANCE.snapshot("", "");
        int syntaxes = manifest.entities().stream().mapToInt(entity -> entity.syntaxes().size()).sum()
            + manifest.core().size() + manifest.events().size();
        return List.of(
            "DiSky: " + plugin.getDescription().getVersion(),
            "JDA: " + JDAInfo.VERSION,
            "Skript: " + Skript.getVersion(),
            "Server: " + Bukkit.getName() + " " + Bukkit.getVersion(),
            "Syntaxes: " + syntaxes,
            "Bots: " + DiSky5.getBots().all().size());
    }

    private void bots(CommandSender sender) {
        List<String> lines = BotDescriptions.sorted(DiSky5.getBots().all()).stream()
            .map(BotDescriptions::summary).toList();
        reply(sender, "Bots (" + lines.size() + ")", lines.isEmpty() ? List.of("No bot is loaded.") : lines);
    }

    private void bot(CommandSender sender, String name) {
        if (name.isEmpty()) {
            error(sender, "Usage: /disky bot <name>");
            return;
        }
        Bot bot = DiSky5.getBots().byName(name);
        if (bot == null)
            error(sender, "No bot is named '" + name + "'. Run /disky bots to list them.");
        else
            reply(sender, "Bot " + bot, BotDescriptions.details(bot));
    }

    private void reload(CommandSender sender) {
        DiSkyConfig.Reload reload = DiSkyConfig.reload(plugin.configFile(), plugin.defaultConfig(), warning -> {
            plugin.getLogger().warning(warning);
            error(sender, warning);
        });
        if (reload == null) {
            error(sender, "config.yml was not reloaded; the previous configuration stays active.");
            return;
        }
        List<String> lines = new ArrayList<>();
        lines.add(reload.changed().isEmpty() ? "Nothing changed." : "Changed: " + String.join(", ", reload.changed()));
        if (!reload.needRestart().isEmpty())
            lines.add("Restart the server to apply: " + String.join(", ", reload.needRestart()));
        reply(sender, "config.yml reloaded", lines);
    }

    private void debug(CommandSender sender) {
        Path file = plugin.getDataFolder().toPath().resolve("debug.txt");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, report(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            error(sender, "Could not write " + file + ": " + ex.getMessage());
            return;
        }
        reply(sender, "Debug report", List.of("Written to " + file + "."));
    }

    private String report() {
        DiSkyConfig config = DiSkyConfig.get();
        DisabledSyntax.Resolution disabled = DisabledSyntax.applied();
        return new DebugReport()
            .section("Versions", versions())
            .section("System", List.of(
                "Generated: " + Instant.now(),
                "OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version")
                    + " (" + System.getProperty("os.arch") + ")",
                "Java: " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")",
                "Memory: " + (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1_048_576
                    + " MB used of " + Runtime.getRuntime().maxMemory() / 1_048_576 + " MB"))
            .section("Plugins", Arrays.stream(Bukkit.getPluginManager().getPlugins()).map(this::describe).toList())
            .section("Skript addons", Skript.instance().addons().stream()
                .map(addon -> addon.name() + " (" + addon.source().getName() + ")").sorted().toList())
            .bots(DiSky5.getBots().all())
            .section("Configuration", List.of(
                "errors.ignored-codes: " + config.ignoredCodes(),
                "errors.stacktrace: " + config.stacktrace(),
                "syntax.disabled: " + config.disabledSyntax(),
                "syntax.collision-warnings: " + config.collisionWarnings(),
                "syntax.readable-token: " + config.readableToken(),
                "bots.shutdown-timeout: " + config.shutdownTimeout(),
                "debug: " + config.debug()))
            .section("Disabled syntaxes", disabled.references())
            .section("syntax.disabled problems", disabled.warnings())
            .section("Syntax collisions", collisions())
            .render();
    }

    private String describe(Plugin other) {
        return other.getName() + " " + other.getDescription().getVersion() + (other.isEnabled() ? "" : " (disabled)");
    }

    private static List<String> collisions() {
        try {
            return SyntaxCollisionCheck.shadowed();
        } catch (Throwable t) {
            return List.of("The check failed: " + t);
        }
    }

    private static void reply(CommandSender sender, String title, List<String> lines) {
        sender.sendMessage(Component.text("[DiSky] " + title, NamedTextColor.AQUA));
        for (String line : lines)
            sender.sendMessage(Component.text("  " + line, NamedTextColor.GRAY));
    }

    private static void error(CommandSender sender, String message) {
        sender.sendMessage(Component.text("[DiSky] " + message, NamedTextColor.RED));
    }
}
