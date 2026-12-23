package net.itsthesky.disky5.elements.conditions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.itsthesky.disky5.api.embeds.EmbedTemplates;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Embed Template Exists")
@Description("Whether an embed template is registered under this name (case-insensitive).")
@Examples({
    "if embed template \"default\" exists:",
    "if embed template \"welcome\" is not registered:"
})
@Since("5.0.0-b3")
public final class CondEmbedTemplateExists extends Condition {

    private Expression<String> names;

    public static void register() {
        ManualSyntax.condition(CondEmbedTemplateExists.class,
            "[the] [discord] embed template[s] [named] %strings% (exist[s]|(is|are) registered)",
            "[the] [discord] embed template[s] [named] %strings% (do[es](n't| not) exist|(is|are)(n't| not) registered)");
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        names = (Expression<String>) expressions[0];
        setNegated(matchedPattern == 1);
        return true;
    }

    @Override
    public boolean check(@NotNull Event event) {
        return names.check(event, EmbedTemplates::exists, isNegated());
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return "embed template " + names.toString(event, debug) + (isNegated() ? " does not exist" : " exists");
    }
}
