package net.itsthesky.disky5.descriptors;

import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.itsthesky.disky5.annotations.Condition;
import net.itsthesky.disky5.annotations.ConditionType;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptType(name = "emoji", jda = Emoji.class)
@Documentation(
    name = "Emoji",
    description = {"Any Discord emoji: a unicode emoji or a custom one (an 'emote').",
        "It displays as the emoji itself, or as <:name:id> for a custom emoji, so it renders when sent."},
    since = "5.0.0-a2")
public final class EmojiBaseType {

    @Condition(property = "[a] custom [(emoji|emote)]", type = ConditionType.BE)
    @Documentation(
        name = "Emoji is Custom",
        description = "Whether the emoji is a custom guild emote, not a unicode one.",
        examples = "if event-emote is a custom emoji:",
        since = "5.0.0-b3")
    public static boolean custom(Emoji emoji) {
        return emoji.getType() == Emoji.Type.CUSTOM;
    }

    @Condition(property = "[a] unicode [(emoji|emote)]", type = ConditionType.BE)
    @Documentation(
        name = "Emoji is Unicode",
        description = "Whether the emoji is a standard unicode emoji, such as a thumbs up.",
        examples = "if {_emoji} is a unicode emoji:",
        since = "5.0.0-b3")
    public static boolean unicode(Emoji emoji) {
        return emoji.getType() == Emoji.Type.UNICODE;
    }
}
