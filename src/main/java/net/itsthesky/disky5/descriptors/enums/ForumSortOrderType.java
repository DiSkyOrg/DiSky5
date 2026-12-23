package net.itsthesky.disky5.descriptors.enums;

import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.itsthesky.disky5.annotations.SkriptEnum;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptEnum(name = "forumsortorder", jda = IPostContainer.SortOrder.class)
@Documentation(
    name = "Forum Sort Order",
    description = "How the posts of a forum or media channel are sorted: recent activity or creation time.",
    examples = "await set default sort order of {_forum} to recent activity",
    since = "5.0.0-b3")
public final class ForumSortOrderType {
}
