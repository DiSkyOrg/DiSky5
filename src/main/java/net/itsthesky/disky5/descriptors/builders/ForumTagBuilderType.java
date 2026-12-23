package net.itsthesky.disky5.descriptors.builders;

import net.dv8tion.jda.api.entities.channel.forums.ForumTagData;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.Emojis;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "forumtagbuilder", jda = ForumTagData.class)
@Documentation(
    name = "Forum Tag Builder",
    description = "A forum tag that is not on any forum yet: add it to the discord tags of a forum or media channel to create it.",
    since = "5.0.0-b3")
public final class ForumTagBuilderType {

    private ForumTagBuilderType() {}

    @New("[a] new forum tag named %string% [with [the] emoji %-emote/emojis/string%]")
    @Documentation(
        name = "New Forum Tag",
        description = "Creates a forum tag (20 characters at most) to add to a forum or media channel.",
        examples = {"set {_tag} to a new forum tag named \"solved\" with emoji \"✅\"",
            "await add {_tag} to discord tags of {_forum}"},
        since = "5.0.0-b3")
    public static ForumTagData newForumTag(String name, @Nullable Object emoji) {
        return new ForumTagData(name).setEmoji(Emojis.from(emoji));
    }

    @New("[a] new moderated forum tag named %string% [with [the] emoji %-emote/emojis/string%]")
    @Documentation(
        name = "New Moderated Forum Tag",
        description = "Creates a forum tag only members who can manage threads may apply to a post.",
        examples = "await add a new moderated forum tag named \"staff\" to discord tags of {_forum}",
        since = "5.0.0-b3")
    public static ForumTagData newModeratedForumTag(String name, @Nullable Object emoji) {
        return newForumTag(name, emoji).setModerated(true);
    }

    @Property(value = "name", shared = true)
    public static String discordName(ForumTagData tag) {
        return tag.getName();
    }
}
