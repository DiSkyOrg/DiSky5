package net.itsthesky.disky5.elements.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import net.itsthesky.disky5.api.embeds.EmbedTemplates;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Embed Template Names")
@Description("The names of every registered embed template, in alphabetical order.")
@Examples("send \"Templates: %embed template names%\" to console")
@Since("5.0.0-b3")
public final class ExprEmbedTemplateNames extends SimpleExpression<String> {

    public static void register() {
        ManualSyntax.expression(ExprEmbedTemplateNames.class, String.class, true, ExpressionType.SIMPLE,
            "[all] [the] [registered] [discord] embed template names");
    }

    @Override
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        return true;
    }

    @Override
    protected String @NotNull [] get(@NotNull Event event) {
        return EmbedTemplates.names().toArray(new String[0]);
    }

    @Override
    public boolean isSingle() {
        return false;
    }

    @Override
    public @NotNull Class<? extends String> getReturnType() {
        return String.class;
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return "the embed template names";
    }
}
