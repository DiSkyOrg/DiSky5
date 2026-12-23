package net.itsthesky.disky5.descriptors.enums;

import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.itsthesky.disky5.annotations.SkriptEnum;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptEnum(name = "forumlayout", jda = ForumChannel.Layout.class)
@Documentation(
    name = "Forum Layout",
    description = "How the posts of a forum channel are shown: default view, list view or gallery view.",
    examples = "await set default layout of {_forum} to list view",
    since = "5.0.0-b3")
public final class ForumLayoutType {
}
