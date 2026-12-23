package net.itsthesky.disky5.elements.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.config.Node;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import net.dv8tion.jda.api.interactions.Interaction;
import net.itsthesky.disky5.api.events.DiSkyBukkitEvent;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import net.itsthesky.disky5.core.DiSkyRuntimeHandler;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Interaction Locale")
@Description({
    "The language of the user who used a component, modal or application command, as a Discord locale "
        + "tag such as 'fr' or 'en-US'. The guild locale is the preferred language of the guild.",
    "Only available in interaction events. The guild locale is none in a private message."
})
@Examples({
    "on button click:",
    "\tif user locale is \"fr\":",
    "\t\treply with \"Bonjour !\""
})
@Since("5.0.0-b3")
public final class ExprInteractionLocale extends SimpleExpression<String> {

    private boolean guild;
    private Node node;

    public static void register() {
        ManualSyntax.expression(ExprInteractionLocale.class, String.class, false, ExpressionType.SIMPLE,
            "[the] [discord] user locale",
            "[the] [discord] guild locale");
    }

    @Override
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        Class<? extends Event>[] events = getParser().getCurrentEvents();
        if (events == null || events.length == 0)
            return reject();
        for (Class<? extends Event> event : events)
            if (!DiSkyBukkitEvent.class.isAssignableFrom(event))
                return reject();
        guild = matchedPattern == 1;
        node = getParser().getNode();
        return true;
    }

    private static boolean reject() {
        Skript.error("The user and guild locales can only be read in a DiSky interaction event "
            + "(a button click, a dropdown click, a modal, a slash command...).");
        return false;
    }

    @Override
    protected String @Nullable [] get(@NotNull Event event) {
        if (!(event instanceof DiSkyBukkitEvent bukkit) || !(bukkit.getJdaEvent() instanceof Interaction interaction)) {
            DiSkyRuntimeHandler.error(new IllegalStateException(
                "this event is not an interaction, it has no locale"), node, event);
            return new String[0];
        }
        if (!guild)
            return new String[]{interaction.getUserLocale().getLocale()};
        return interaction.isFromGuild()
            ? new String[]{interaction.getGuildLocale().getLocale()}
            : new String[0];
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public @NotNull Class<? extends String> getReturnType() {
        return String.class;
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return guild ? "the guild locale" : "the user locale";
    }
}
