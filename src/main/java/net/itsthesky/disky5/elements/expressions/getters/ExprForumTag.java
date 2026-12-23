package net.itsthesky.disky5.elements.expressions.getters;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.doc.Since;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.itsthesky.disky5.api.forums.ForumTags;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Forum Tag By Name")
@Description("The tag of a forum or media channel with the given name, ignoring case; none when there is no such tag. "
    + "Read from cache, no 'await' needed.")
@Examples("set {_tag} to tag named \"solved\" of {_forum}")
@Since("5.0.0-b3")
public final class ExprForumTag extends SimpleExpression<ForumTag> {

    private Expression<String> name;
    private Expression<IPostContainer> channel;

    public static void register() {
        ManualSyntax.expression(ExprForumTag.class, ForumTag.class, false, ExpressionType.COMBINED,
            "[the] [forum] tag (named|with [the] name) %string% (of|from|in) [the] [channel] %postcontainer%");
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        name = (Expression<String>) expressions[0];
        channel = (Expression<IPostContainer>) expressions[1];
        return true;
    }

    @Override
    protected ForumTag @Nullable [] get(@NotNull Event event) {
        String wanted = name.getSingle(event);
        IPostContainer forum = channel.getSingle(event);
        if (wanted == null || forum == null) return new ForumTag[0];
        ForumTag tag = ForumTags.named(forum, wanted);
        return tag == null ? new ForumTag[0] : new ForumTag[]{tag};
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public @NotNull Class<? extends ForumTag> getReturnType() {
        return ForumTag.class;
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return "tag named " + name.toString(event, debug) + " of " + channel.toString(event, debug);
    }
}
