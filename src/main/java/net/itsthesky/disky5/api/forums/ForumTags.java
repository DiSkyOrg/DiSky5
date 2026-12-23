package net.itsthesky.disky5.api.forums;

import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.forums.BaseForumTag;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.entities.channel.forums.ForumTagData;
import net.dv8tion.jda.internal.entities.channel.concrete.ThreadChannelImpl;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class ForumTags {

    public static final int MAX_AVAILABLE_TAGS = 20;

    public enum Change { SET, ADD, REMOVE }

    private ForumTags() {}

    public static @Nullable ForumTag named(IPostContainer forum, String name) {
        List<ForumTag> matches = forum.getAvailableTagsByName(name, true);
        return matches.isEmpty() ? null : matches.get(0);
    }

    public static List<BaseForumTag> editAvailable(List<ForumTag> current, Change change, Object[] values) {
        List<BaseForumTag> result = change == Change.SET ? new ArrayList<>() : new ArrayList<>(current);
        for (Object value : values) {
            ForumTag existing = find(current, value);
            if (change == Change.REMOVE) {
                if (existing != null) result.remove(existing);
                continue;
            }
            // A tag built by the script is always a creation, even when its name is already taken.
            BaseForumTag tag = existing != null && !(value instanceof ForumTagData) ? existing : copy(value);
            if (result.contains(tag)) continue;
            if (result.stream().anyMatch(other -> other.getName().equalsIgnoreCase(tag.getName())))
                throw new IllegalArgumentException("a forum cannot have two tags named '" + tag.getName()
                    + "', remove the old one first or add it only once");
            result.add(tag);
        }
        if (result.size() > MAX_AVAILABLE_TAGS)
            throw new IllegalArgumentException("a forum can have " + MAX_AVAILABLE_TAGS + " tags at most, this would give it "
                + result.size());
        return result;
    }

    public static List<ForumTag> editApplied(List<ForumTag> available, List<ForumTag> applied,
                                             Change change, Object[] values) {
        Set<ForumTag> result = change == Change.SET ? new LinkedHashSet<>() : new LinkedHashSet<>(applied);
        for (Object value : values) {
            ForumTag tag = value instanceof ForumTagData ? null : find(available, value);
            if (tag == null) throw unknown(available, value);
            if (change == Change.REMOVE) result.remove(tag);
            else result.add(tag);
        }
        if (result.size() > IPostContainer.MAX_POST_TAGS)
            throw new IllegalArgumentException("a post can have " + IPostContainer.MAX_POST_TAGS
                + " tags at most, this would give it " + result.size());
        return List.copyOf(result);
    }

    public static List<ForumTag> applied(ThreadChannel thread) {
        if (!(thread.getParentChannel() instanceof IPostContainer forum)) return List.of();
        // JDA's getAppliedTags only looks under a forum parent and returns nothing for a media post.
        if (forum instanceof ForumChannel || !(thread instanceof ThreadChannelImpl impl)) return thread.getAppliedTags();
        Set<Long> ids = rawAppliedTagIds(impl);
        return forum.getAvailableTags().stream().filter(tag -> ids.contains(tag.getIdLong())).toList();
    }

    // Reflective because the returned set is a Trove type, which is not on the compile classpath.
    private static Set<Long> rawAppliedTagIds(ThreadChannelImpl thread) {
        try {
            Object set = ThreadChannelImpl.class.getMethod("getAppliedTagsSet").invoke(thread);
            long[] ids = (long[]) set.getClass().getMethod("toArray").invoke(set);
            return Arrays.stream(ids).boxed().collect(Collectors.toSet());
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("cannot read the tags of this media post with this JDA version", ex);
        }
    }

    private static @Nullable ForumTag find(List<ForumTag> tags, Object value) {
        for (ForumTag tag : tags) {
            if (value instanceof ForumTag other) {
                if (tag.getIdLong() == other.getIdLong()) return tag;
            } else if (value instanceof BaseForumTag other) {
                if (tag.getName().equalsIgnoreCase(other.getName())) return tag;
            } else if (value instanceof String text && tag.getId().equals(text)) {
                return tag;
            }
        }
        if (value instanceof String text)
            for (ForumTag tag : tags)
                if (tag.getName().equalsIgnoreCase(text)) return tag;
        return null;
    }

    private static ForumTagData copy(Object value) {
        if (value instanceof BaseForumTag tag)
            return new ForumTagData(tag.getName()).setEmoji(tag.getEmoji()).setModerated(tag.isModerated());
        if (value instanceof String name)
            return new ForumTagData(name);
        throw new IllegalArgumentException("a forum tag must be a tag or a tag name, not '" + value + "'");
    }

    private static IllegalArgumentException unknown(List<ForumTag> available, Object value) {
        String name = value instanceof BaseForumTag tag ? tag.getName() : String.valueOf(value);
        String known = available.isEmpty() ? "it has no tag"
            : "its tags are " + available.stream().map(ForumTag::getName).collect(Collectors.joining(", "));
        return new IllegalArgumentException("the forum has no tag '" + name + "' (" + known
            + "), add it to the discord tags of the forum first");
    }
}
