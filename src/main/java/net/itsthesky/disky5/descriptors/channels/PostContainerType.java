package net.itsthesky.disky5.descriptors.channels;

import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.requests.RestAction;
import net.itsthesky.disky5.annotations.Condition;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.Emojis;
import net.itsthesky.disky5.api.forums.ForumTags;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SkriptType(name = "postcontainer", jda = IPostContainer.class, parent = GuildChannelType.class)
@Documentation(
    name = "Post Channel",
    description = "A channel holding posts: a forum channel or a media channel.",
    since = "5.0.0-b3")
public final class PostContainerType {

    @Property("discord tags")
    @Documentation(
        name = "Forum Tags",
        description = {
            "The tags a forum or media channel offers (20 at most). Read from cache.",
            "Set, add, remove and delete send one request. Accepts new forum tags, existing ones and names; "
                + "a tag coming from another forum is copied. Use 'await' to wait for Discord."
        },
        examples = {"set {_tags::*} to discord tags of {_forum}",
            "await add a new forum tag named \"solved\" with emoji \"✅\" to discord tags of {_forum}",
            "await remove \"solved\" from discord tags of {_forum}"},
        since = "5.0.0-b3")
    public static List<ForumTag> tags(IPostContainer channel) {
        return channel.getAvailableTags();
    }

    @Property.Setter("discord tags")
    public static RestAction<?> setTags(IPostContainer channel, Object[] values) {
        return editTags(channel, ForumTags.Change.SET, values);
    }

    @Property.Adder("discord tags")
    public static RestAction<?> addTags(IPostContainer channel, Object[] values) {
        return editTags(channel, ForumTags.Change.ADD, values);
    }

    @Property.Remover("discord tags")
    public static RestAction<?> removeTags(IPostContainer channel, Object[] values) {
        return editTags(channel, ForumTags.Change.REMOVE, values);
    }

    private static RestAction<?> editTags(IPostContainer channel, ForumTags.Change change, Object[] values) {
        return channel.getManager().setAvailableTags(
            ForumTags.editAvailable(channel.getAvailableTags(), change, values));
    }

    @Property("tag required")
    @Documentation(
        name = "Forum Tag Required",
        description = "Whether a new post must have at least one tag. Settable; use 'await' to wait for Discord.",
        examples = "await set tag required of {_forum} to true",
        since = "5.0.0-b3")
    public static boolean tagRequired(IPostContainer channel) {
        return channel.isTagRequired();
    }

    @Property.Setter("tag required")
    public static RestAction<?> setTagRequired(IPostContainer channel, boolean value) {
        return channel.getManager().setTagRequired(value);
    }

    @Condition(patterns = {
        "%postcontainers% (is|are) tag required",
        "%postcontainers% (isn't|is not|aren't|are not) tag required"
    }, negated = {1})
    @Documentation(
        name = "Forum Requires a Tag",
        description = "Whether a new post of this forum or media channel must have at least one tag.",
        examples = "if {_forum} is tag required:",
        since = "5.0.0-b3")
    public static boolean isTagRequired(IPostContainer channel) {
        return channel.isTagRequired();
    }

    @Property("default sort order")
    @Documentation(
        name = "Forum Default Sort Order",
        description = "How posts are sorted by default: recent activity or creation time. Settable; use 'await' to wait for Discord.",
        examples = "await set default sort order of {_forum} to creation time",
        since = "5.0.0-b3")
    public static IPostContainer.SortOrder defaultSortOrder(IPostContainer channel) {
        return channel.getDefaultSortOrder();
    }

    @Property.Setter("default sort order")
    public static RestAction<?> setDefaultSortOrder(IPostContainer channel, IPostContainer.SortOrder value) {
        return channel.getManager().setDefaultSortOrder(value);
    }

    @Property("default reaction")
    @Documentation(
        name = "Forum Default Reaction",
        description = {
            "The emoji proposed as a reaction on every new post, or none.",
            "Set it to an emote, a unicode emoji or a string; delete it to remove it. Use 'await' to wait for Discord."
        },
        examples = {"await set default reaction of {_forum} to \"👍\"",
            "await delete default reaction of {_forum}"},
        since = "5.0.0-b3")
    public static @Nullable Emoji defaultReaction(IPostContainer channel) {
        return channel.getDefaultReaction();
    }

    // Array-valued only so that 'delete' can clear it.
    @Property.Setter("default reaction")
    public static RestAction<?> setDefaultReaction(IPostContainer channel, Object[] values) {
        if (values.length > 1)
            throw new IllegalArgumentException("a forum has a single default reaction, give one emoji");
        return channel.getManager().setDefaultReaction(values.length == 0 ? null : Emojis.from(values[0]));
    }
}
