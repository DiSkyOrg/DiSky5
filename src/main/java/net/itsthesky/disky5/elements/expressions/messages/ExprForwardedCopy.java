package net.itsthesky.disky5.elements.expressions.messages;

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
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.itsthesky.disky5.api.async.DiSkyAsync;
import net.itsthesky.disky5.api.syntax.ManualSyntax;
import net.itsthesky.disky5.core.DiSkyRuntimeHandler;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Name("Forwarded Copy")
@Description({
    "Forwards a message to a channel and returns the message that was sent there. "
        + "Every time it is read, the message is forwarded once more.",
    "This sends to Discord, so it needs 'await'. To forward without keeping the copy, use the 'forward' effect."
})
@Examples({
    "await set {_copy} to the forwarded copy of event-message to {_channel}",
    "react to {_copy} with \"✅\""
})
@Since("5.0.0-b3")
public final class ExprForwardedCopy extends SimpleExpression<Message> {

    private Expression<Message> message;
    private Expression<MessageChannel> channel;
    private Node node;

    public static void register() {
        ManualSyntax.expression(ExprForwardedCopy.class, Message.class, false, ExpressionType.COMBINED,
            "[the] forwarded copy of [the] [message] %message% (to|in) [the] [channel] %messagechannel%");
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?> @NotNull [] expressions, int matchedPattern,
                        @NotNull Kleenean isDelayed, SkriptParser.@NotNull ParseResult parseResult) {
        if (!DiSkyAsync.isParsingInsideAwait()) {
            Skript.error("'the forwarded copy of' sends a message to Discord and requires 'await'");
            return false;
        }
        message = (Expression<Message>) expressions[0];
        channel = (Expression<MessageChannel>) expressions[1];
        node = getParser().getNode();
        return true;
    }

    @Override
    protected Message @Nullable [] get(@NotNull Event event) {
        Message source = message.getSingle(event);
        MessageChannel target = channel.getSingle(event);
        if (source == null || target == null) return new Message[0];
        try {
            return new Message[]{source.forwardTo(target).complete()};
        } catch (Throwable t) {
            DiSkyRuntimeHandler.error(t, node, event);
            return new Message[0];
        }
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public @NotNull Class<? extends Message> getReturnType() {
        return Message.class;
    }

    @Override
    public @NotNull String toString(@Nullable Event event, boolean debug) {
        return "the forwarded copy of " + message.toString(event, debug) + " to " + channel.toString(event, debug);
    }
}
