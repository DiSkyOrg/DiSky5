package net.itsthesky.disky5.events.component;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.events.interaction.component.MenuActionItemInteractionEvent;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.annotations.events.EventExpression;
import net.itsthesky.disky5.annotations.events.EventValue;
import net.itsthesky.disky5.annotations.events.SkriptEvent;
import net.itsthesky.disky5.api.components.MenuItemBuilder;
import org.jetbrains.annotations.Nullable;

@SkriptEvent(
        name = "Menu Item Click",
        patterns = {"menu item click[ed]", "overflow menu click[ed]"},
        jda = MenuActionItemInteractionEvent.class
)
@Documentation(
        name = "Menu Item Click",
        description = {
                "Fired when an item of an overflow menu sent by the bot is clicked. Link items never fire it.",
                "You can use the `clicked id` to get the id of the item, and `event-menuitem` is the item itself.",
                "",
                "!!! info \"Modal can be shown in this interaction!\""
        },
        examples = {
                "on menu item clicked:",
                "\treply with hidden \"You clicked the item with id '%clicked id%'!\" # This will defer the interaction!"
        },
        since = "5.0.0-b2"
)
public final class EvtMenuItemClick {

    @EventValue
    public static String componentId(MenuActionItemInteractionEvent event) {
        return event.getComponentId();
    }

    @EventValue
    public static MenuItemBuilder menuitem(MenuActionItemInteractionEvent event) {
        return MenuItemBuilder.from(event.getItem());
    }

    @EventValue
    public static @Nullable Guild guild(MenuActionItemInteractionEvent event) {
        return event.getGuild();
    }

    @EventValue
    public static User user(MenuActionItemInteractionEvent event) {
        return event.getUser();
    }

    @EventValue
    public static @Nullable Member member(MenuActionItemInteractionEvent event) {
        return event.getMember();
    }

    @EventValue
    public static Number messageId(MenuActionItemInteractionEvent event) {
        return event.getMessageIdLong();
    }

    @EventValue
    public static Message message(MenuActionItemInteractionEvent event) {
        return event.getMessage();
    }

    @EventValue
    public static Channel channel(MenuActionItemInteractionEvent event) {
        return event.getChannel();
    }

    @EventExpression("click[ed] (id|component id|item id)")
    public static String clickedId(MenuActionItemInteractionEvent event) {
        return event.getComponentId();
    }
}
