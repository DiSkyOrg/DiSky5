package net.itsthesky.disky5.descriptors;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageReaction;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.requests.RestAction;
import net.itsthesky.disky5.annotations.Condition;
import net.itsthesky.disky5.annotations.ConditionType;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.core.DiSkyRuntimeHandler;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;

@SkriptType(name = "reaction", jda = MessageReaction.class)
@Documentation(
    name = "Reaction",
    description = {"One emoji reaction of a message, with how many users added it. It displays as its emoji.",
        "Reactions read from a message ('reactions of %message%') know their counts, as they were when the "
            + "message was fetched. The 'event-reaction' of a reaction add or remove event does not: use "
            + "'await' to read its counts, and get it from 'reaction message' before checking 'is self' or 'is super'."},
    since = "5.0.0-b3")
public final class MessageReactionType {

    private MessageReactionType() {}

    @Property("reacted emoji")
    @Documentation(
        name = "Reaction Emoji",
        description = "The emoji of a reaction, unicode or custom.",
        examples = {"loop reactions of {_message}:",
            "\tsend \"%reacted emoji of loop-value%\" to console"},
        since = "5.0.0-b3")
    public static Emoji reactedEmoji(MessageReaction reaction) {
        return reaction.getEmoji();
    }

    @Property("reaction count")
    @Documentation(
        name = "Reaction Count",
        description = {"How many users added this reaction, super reactions included.",
            "With 'await', the message is fetched again and the current count is returned (0 once the "
                + "reaction is gone). The reaction of an event has no count of its own and needs 'await'."},
        examples = {"send \"%reaction count of loop-value%\" to console",
            "await set {_count} to reaction count of event-reaction"},
        since = "5.0.0-b3")
    public static @Nullable Integer reactionCount(MessageReaction reaction) {
        return cachedCount(reaction, MessageReaction::getCount);
    }

    @Property.Retrieve("reaction count")
    public static RestAction<Integer> retrieveReactionCount(MessageReaction reaction) {
        return retrieveCount(reaction, MessageReaction::getCount);
    }

    @Property("normal reaction count")
    @Documentation(
        name = "Normal Reaction Count",
        description = {"How many users added this reaction as a normal (not super) reaction.",
            "Behaves like 'reaction count' regarding 'await' and event reactions."},
        examples = "send \"%normal reaction count of loop-value%\" to console",
        since = "5.0.0-b3")
    public static @Nullable Integer normalReactionCount(MessageReaction reaction) {
        return cachedCount(reaction, r -> r.getCount(MessageReaction.ReactionType.NORMAL));
    }

    @Property.Retrieve("normal reaction count")
    public static RestAction<Integer> retrieveNormalReactionCount(MessageReaction reaction) {
        return retrieveCount(reaction, r -> r.getCount(MessageReaction.ReactionType.NORMAL));
    }

    @Property("super reaction count")
    @Documentation(
        name = "Super Reaction Count",
        description = {"How many users added this reaction as a super reaction.",
            "Behaves like 'reaction count' regarding 'await' and event reactions."},
        examples = "send \"%super reaction count of loop-value%\" to console",
        since = "5.0.0-b3")
    public static @Nullable Integer superReactionCount(MessageReaction reaction) {
        return cachedCount(reaction, r -> r.getCount(MessageReaction.ReactionType.SUPER));
    }

    @Property.Retrieve("super reaction count")
    public static RestAction<Integer> retrieveSuperReactionCount(MessageReaction reaction) {
        return retrieveCount(reaction, r -> r.getCount(MessageReaction.ReactionType.SUPER));
    }

    @Property.Retrieve("reacted users")
    @Documentation(
        name = "Reacted Users",
        description = {"Every user who added this reaction, super reactions included.",
            "This asks Discord (one request per 100 users), so it needs 'await'."},
        examples = "await set {_users::*} to reacted users of loop-value",
        since = "5.0.0-b3")
    public static List<User> reactedUsers(MessageReaction reaction) {
        Set<User> users = new LinkedHashSet<>(reaction.retrieveUsers().stream().toList());
        if (!reaction.hasCount() || reaction.getCount(MessageReaction.ReactionType.SUPER) > 0)
            users.addAll(reaction.retrieveUsers(MessageReaction.ReactionType.SUPER).stream().toList());
        return List.copyOf(users);
    }

    @Condition(property = "super [reaction]", type = ConditionType.BE)
    @Documentation(
        name = "Reaction is Super",
        description = {"Whether at least one user added this reaction as a super reaction.",
            "Unknown for the reaction of an event: that reports an error and counts as not super."},
        examples = "if loop-value is super:",
        since = "5.0.0-b3")
    public static boolean superReaction(MessageReaction reaction) {
        return !isFromEvent(reaction) && reaction.getCount(MessageReaction.ReactionType.SUPER) > 0;
    }

    @Condition(property = "self [reaction]", type = ConditionType.BE)
    @Documentation(
        name = "Reaction is Self",
        description = {"Whether the bot itself added this reaction.",
            "Unknown for the reaction of an event: that reports an error and counts as not self."},
        examples = "if loop-value is self:",
        since = "5.0.0-b3")
    public static boolean selfReaction(MessageReaction reaction) {
        return !isFromEvent(reaction) && reaction.isSelf();
    }

    // Gateway reaction events carry no counts and report 'self' as false whatever the truth is.
    private static boolean isFromEvent(MessageReaction reaction) {
        if (reaction.hasCount())
            return false;
        DiSkyRuntimeHandler.error(new IllegalStateException("the reaction of an event does not carry its count "
            + "or who added it; read a count with 'await', or take the reaction from the reactions of "
            + "'reaction message'"), null, null, false);
        return true;
    }

    private static @Nullable Integer cachedCount(MessageReaction reaction, ToIntFunction<MessageReaction> count) {
        return isFromEvent(reaction) ? null : count.applyAsInt(reaction);
    }

    private static RestAction<Integer> retrieveCount(MessageReaction reaction, ToIntFunction<MessageReaction> count) {
        return reaction.getChannel().retrieveMessageById(reaction.getMessageId()).map((Message message) -> {
            MessageReaction fresh = message.getReaction(reaction.getEmoji());
            return fresh == null ? 0 : count.applyAsInt(fresh);
        });
    }
}
