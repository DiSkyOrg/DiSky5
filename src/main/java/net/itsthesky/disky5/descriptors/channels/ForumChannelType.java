package net.itsthesky.disky5.descriptors.channels;

import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.requests.RestAction;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptType(name = "forumchannel", jda = ForumChannel.class, parent = StandardGuildChannelType.class)
public final class ForumChannelType {

    @Property("default layout")
    @Documentation(
        name = "Forum Default Layout",
        description = "How posts are shown by default: default view, list view or gallery view. Forum channels only. "
            + "Settable; use 'await' to wait for Discord.",
        examples = "await set default layout of {_forum} to gallery view",
        since = "5.0.0-b3")
    public static ForumChannel.Layout defaultLayout(ForumChannel channel) {
        return channel.getDefaultLayout();
    }

    @Property.Setter("default layout")
    public static RestAction<?> setDefaultLayout(ForumChannel channel, ForumChannel.Layout value) {
        return channel.getManager().setDefaultLayout(value);
    }
}
