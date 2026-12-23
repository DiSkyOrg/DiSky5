package net.itsthesky.disky5.elements.effects;

import ch.njol.skript.Skript;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.itsthesky.disky5.DiSky5;
import net.itsthesky.disky5.core.Bot;
import net.itsthesky.disky5.core.DiSkyRuntimeHandler;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@Name("Shutdown Bot")
@Description("Disconnects the given bot(s) from Discord and unloads them. The bot can be logged in again afterwards.")
@Examples({
    "shutdown the bot named \"my-bot\"",
    "stop the bot {_bot}"
})
@Since("5.0.0-a1")
public final class EffShutdownBot extends Effect {

    private @Nullable Expression<Bot> bots;
    private @Nullable Expression<String> names;

    public static void register() {
        ManualSyntax.effect(EffShutdownBot.class,
            "(shut[ ]down|stop|disconnect) [the] [discord] bot[s] named %strings%",
            "(shut[ ]down|stop|disconnect) [the] [discord] bot[s] %bots%");
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        if (matchedPattern == 0)
            names = (Expression<String>) expressions[0];
        else
            bots = (Expression<Bot>) expressions[0];
        return true;
    }

    @Override
    protected void execute(@NotNull Event event) {
        for (Bot bot : targets(event)) {
            try {
                bot.shutdown();
            } catch (Throwable t) {
                DiSkyRuntimeHandler.error(t);
            }
        }
    }

    private Bot[] targets(Event event) {
        if (names == null)
            return bots.getArray(event);
        return names.stream(event).map(DiSky5.getBots()::byName).filter(Objects::nonNull).toArray(Bot[]::new);
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return "shutdown " + (names == null ? bots.toString(event, debug) : "the bot named " + names.toString(event, debug));
    }
}
