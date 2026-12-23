package net.itsthesky.disky5.descriptors.channels;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.ThreadMember;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IThreadContainer;
import net.dv8tion.jda.api.entities.channel.concrete.MediaChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.requests.RestAction;
import net.itsthesky.disky5.annotations.Condition;
import net.itsthesky.disky5.annotations.ConditionType;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.forums.ForumTags;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

@SkriptType(name = "threadchannel", jda = ThreadChannel.class, parent = GuildChannelType.class)
public final class ThreadChannelType {

    @Property("discord owner")
    @Documentation(
            name = "Thread Owner",
            description = "The member who created this thread, or null if they are no longer in the guild.",
            examples = "send \"%owner of event-channel%\"",
            since = "5.0.0-a1"
    )
    public static @Nullable Member owner(ThreadChannel channel) {
        return channel.getOwner();
    }

    @Property("message count")
    @Documentation(
            name = "Thread Message Count",
            description = "The number of messages currently tracked in this thread.",
            examples = "send \"%message count of event-channel%\"",
            since = "5.0.0-a1"
    )
    public static int messageCount(ThreadChannel channel) {
        return channel.getMessageCount();
    }

    @Property("archived")
    @Documentation(
            name = "Thread Archived",
            description = "Whether this thread is archived.",
            examples = "if archived of event-channel is true:",
            since = "5.0.0-a1"
    )
    public static boolean archived(ThreadChannel channel) {
        return channel.isArchived();
    }

    @Property.Setter("archived")
    public static RestAction<?> setArchived(ThreadChannel channel, boolean value) {
        return channel.getManager().setArchived(value);
    }

    @Property("locked")
    @Documentation(
            name = "Thread Locked",
            description = "Whether this thread is locked.",
            examples = "if locked of event-channel is true:",
            since = "5.0.0-a1"
    )
    public static boolean locked(ThreadChannel channel) {
        return channel.isLocked();
    }

    @Property.Setter("locked")
    public static RestAction<?> setLocked(ThreadChannel channel, boolean value) {
        return channel.getManager().setLocked(value);
    }

    @Property.Retrieve("thread members")
    @Documentation(
            name = "Thread Members",
            description = {
                "The members who joined this thread. Fetched online, so it requires 'await'.",
                "The 'guild members' intent is required.",
                "Members and users can be added and removed, which also requires 'await'. "
                    + "Removing someone needs the 'manage threads' permission unless the bot owns the private thread."
            },
            examples = {"await set {_members::*} to thread members of event-channel",
                "await add event-member to thread members of event-channel",
                "await remove event-user from thread members of event-channel"},
            since = "5.0.0-a1"
    )
    public static List<Member> threadMembers(ThreadChannel channel) {
        return channel.retrieveThreadMembers().complete().stream()
                .map(ThreadMember::getMember)
                .filter(Objects::nonNull)
                .toList();
    }

    @Property.Adder("thread members")
    public static RestAction<?> addThreadMember(ThreadChannel channel, Object who) {
        return channel.addThreadMemberById(userId(who));
    }

    @Property.Remover("thread members")
    public static RestAction<?> removeThreadMember(ThreadChannel channel, Object who) {
        return channel.removeThreadMemberById(userId(who));
    }

    private static long userId(Object who) {
        if (who instanceof Member member) return member.getIdLong();
        if (who instanceof User user) return user.getIdLong();
        throw new IllegalArgumentException("only a member or a user can be added to or removed from a thread, not '"
            + who + "'");
    }

    @Property("discord tags")
    @Documentation(
            name = "Applied Forum Tags",
            description = {
                "The tags applied to a forum or media post (5 at most). Read from cache.",
                "Set, add, remove and delete send one request; values are tags or tag names of the parent channel. "
                    + "Use 'await' to wait for Discord."
            },
            examples = {"set {_tags::*} to discord tags of event-threadchannel",
                "await add \"solved\" to discord tags of event-threadchannel"},
            since = "5.0.0-b3"
    )
    public static List<ForumTag> tags(ThreadChannel channel) {
        return ForumTags.applied(channel);
    }

    @Property.Setter("discord tags")
    public static RestAction<?> setTags(ThreadChannel channel, Object[] values) {
        return editTags(channel, ForumTags.Change.SET, values);
    }

    @Property.Adder("discord tags")
    public static RestAction<?> addTags(ThreadChannel channel, Object[] values) {
        return editTags(channel, ForumTags.Change.ADD, values);
    }

    @Property.Remover("discord tags")
    public static RestAction<?> removeTags(ThreadChannel channel, Object[] values) {
        return editTags(channel, ForumTags.Change.REMOVE, values);
    }

    private static RestAction<?> editTags(ThreadChannel channel, ForumTags.Change change, Object[] values) {
        IPostContainer forum = postParent(channel, "only forum and media posts have tags");
        List<ForumTag> tags = ForumTags.editApplied(forum.getAvailableTags(), ForumTags.applied(channel), change, values);
        if (tags.isEmpty() && forum.isTagRequired())
            throw new IllegalStateException("'" + forum.getName() + "' requires every post to keep at least one tag");
        if (tags.isEmpty() && forum instanceof MediaChannel)
            throw new IllegalStateException("every tag of a media post cannot be removed (a JDA limitation), keep one");
        return channel.getManager().setAppliedTags(tags);
    }

    private static IPostContainer postParent(ThreadChannel channel, String reason) {
        if (channel.getParentChannel() instanceof IPostContainer forum) return forum;
        throw new IllegalStateException("'" + channel.getName() + "' is not a post: " + reason);
    }

    @Property("pinned")
    @Documentation(
            name = "Post Pinned",
            description = "Whether this forum or media post is pinned at the top of its channel. "
                + "Settable on posts only; use 'await' to wait for Discord.",
            examples = "await set pinned of event-threadchannel to true",
            since = "5.0.0-b3"
    )
    public static boolean pinnedState(ThreadChannel channel) {
        return channel.isPinned();
    }

    @Property.Setter("pinned")
    public static RestAction<?> setPinned(ThreadChannel channel, boolean value) {
        postParent(channel, "only forum and media posts can be pinned");
        return channel.getManager().setPinned(value);
    }

    @Property("invitable")
    @Documentation(
            name = "Thread Invitable",
            description = "Whether members who are not moderators can add others to this private thread; none on a public thread. "
                + "Settable on private threads only; use 'await' to wait for Discord.",
            examples = "await set invitable of {_thread} to false",
            since = "5.0.0-b3"
    )
    public static @Nullable Boolean invitableState(ThreadChannel channel) {
        return channel.getType() == ChannelType.GUILD_PRIVATE_THREAD ? channel.isInvitable() : null;
    }

    @Property.Setter("invitable")
    public static RestAction<?> setInvitable(ThreadChannel channel, boolean value) {
        return channel.getManager().setInvitable(value);
    }

    @Condition(patterns = {
            "%threadchannels% (is|are) invitable",
            "%threadchannels% (isn't|is not|aren't|are not) invitable"
    }, negated = {1})
    @Documentation(
            name = "Thread is Invitable",
            description = "Whether this is a private thread whose members can add others.",
            examples = "if event-threadchannel is invitable:",
            since = "5.0.0-b3"
    )
    public static boolean isInvitable(ThreadChannel channel) {
        return channel.getType() == ChannelType.GUILD_PRIVATE_THREAD && channel.isInvitable();
    }

    @Condition(patterns = {
            "%threadchannels% (is|are) archived",
            "%threadchannels% (isn't|is not|aren't|are not) archived"
    }, negated = {1})
    @Documentation(
            name = "Thread is Archived",
            description = "Whether this thread is archived.",
            examples = "if event-threadchannel is archived:",
            since = "5.0.0-b3"
    )
    public static boolean isArchived(ThreadChannel channel) {
        return channel.isArchived();
    }

    @Condition(patterns = {
            "%threadchannels% (is|are) locked",
            "%threadchannels% (isn't|is not|aren't|are not) locked"
    }, negated = {1})
    @Documentation(
            name = "Thread is Locked",
            description = "Whether this thread is locked.",
            examples = "if event-threadchannel is locked:",
            since = "5.0.0-b3"
    )
    public static boolean isLocked(ThreadChannel channel) {
        return channel.isLocked();
    }

    @Property.Retrieve("start message")
    @Documentation(
            name = "Thread Start Message",
            description = {
                "The first message of a forum or media post. Fetched online, so it requires 'await'.",
                "It only exists for posts: for a thread created from a message of a text channel, use 'parent message of'."
            },
            examples = "await set {_message} to start message of event-channel",
            since = "5.0.0-a1"
    )
    public static RestAction<Message> startMessage(ThreadChannel channel) {
        return channel.retrieveStartMessage();
    }

    @Property.Retrieve("parent message")
    @Documentation(
            name = "Thread Parent Message",
            description = {
                "The message this thread was created from, in the parent channel. Fetched online, so it requires 'await'.",
                "For a thread created without a message, this is the notice Discord posts in the parent channel. "
                    + "A forum or media post has none: use 'start message of' instead."
            },
            examples = "await set {_message} to parent message of event-channel",
            since = "5.0.0-b3"
    )
    public static RestAction<Message> parentMessage(ThreadChannel channel) {
        if (!(channel.getParentChannel() instanceof MessageChannel))
            throw new IllegalStateException("'" + channel.getName() + "' is a forum post, it has no parent message; "
                + "use 'start message of' instead");
        return channel.retrieveParentMessage();
    }

    @Property("parent channel")
    @Documentation(
            name = "Thread Parent Channel",
            description = "The channel this thread belongs to: a text, news, forum or media channel.",
            examples = "send \"%name of parent channel of event-channel%\"",
            since = "5.0.0-b3"
    )
    public static IThreadContainer parentChannel(ThreadChannel channel) {
        return channel.getParentChannel();
    }

    @Condition(property = "public", type = ConditionType.BE)
    @Documentation(
            name = "Thread is Public",
            description = "Whether this thread is a public one (anyone who can see the parent channel can join it).",
            examples = "if event-channel is public:",
            since = "5.0.0-a1"
    )
    public static boolean publicThread(ThreadChannel channel) {
        return channel.isPublic();
    }
}
