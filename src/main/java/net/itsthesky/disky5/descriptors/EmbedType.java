package net.itsthesky.disky5.descriptors;

import ch.njol.skript.util.Color;
import ch.njol.skript.util.Date;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.embeds.EmbedTemplates;
import net.itsthesky.disky5.api.embeds.Embeds;
import net.itsthesky.disky5.core.Conversions;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.List;

@SkriptType(name = "embedbuilder", jda = EmbedBuilder.class)
public final class EmbedType {

    @Property("description")
    @Documentation(
            name = "Embed Description",
            description = "The description (main text) of the embed.",
            examples = "set discord description of {_embed} to \"Hello world\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String description(EmbedBuilder embed) {
        StringBuilder sb = embed.getDescriptionBuilder();
        return sb.length() == 0 ? null : sb.toString();
    }

    @Property.Setter("description")
    public static void setDescription(EmbedBuilder embed, @Nullable String value) {
        embed.setDescription(value);
    }

    @Property(value = "title", shared = true)
    @Documentation(
            name = "Embed Title",
            description = "The title of the embed.",
            examples = "set title of {_embed} to \"My title\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String title(EmbedBuilder embed) {
        return Embeds.read(embed).getTitle();
    }

    @Property.Setter(value = "title", shared = true)
    public static void setTitle(EmbedBuilder embed, @Nullable String value) {
        Embeds.setTitle(embed, value);
    }

    @Property("title url")
    @Documentation(
            name = "Embed Title URL",
            description = "The URL the embed title links to.",
            examples = "set title url of {_embed} to \"https://disky.me\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String titleUrl(EmbedBuilder embed) {
        return Embeds.read(embed).getUrl();
    }

    @Property.Setter("title url")
    public static void setTitleUrl(EmbedBuilder embed, @Nullable String value) {
        embed.setUrl(value);
    }

    @Property(value = "color", shared = true)
    @Documentation(
            name = "Embed Color",
            description = "The color of the embed's side bar.",
            examples = "set color of {_embed} to orange",
            since = "5.0.0-a1"
    )
    public static @Nullable Color color(EmbedBuilder embed) {
        return Conversions.color(Embeds.read(embed).getColor());
    }

    @Property.Setter(value = "color", shared = true)
    public static void setColor(EmbedBuilder embed, @Nullable Color value) {
        embed.setColor(Conversions.awt(value));
    }

    @Property("discord author")
    @Documentation(
            name = "Embed Author",
            description = "The author name of the embed.",
            examples = "set discord author of {_embed} to \"DiSky\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String author(EmbedBuilder embed) {
        return Embeds.authorName(embed);
    }

    @Property.Setter("discord author")
    public static void setAuthor(EmbedBuilder embed, @Nullable String value) {
        Embeds.setAuthorName(embed, value);
    }

    @Property("author icon")
    @Documentation(
            name = "Embed Author Icon",
            description = "The author icon URL of the embed.",
            examples = "set author icon of {_embed} to \"https://disky.me/icon.png\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String authorIcon(EmbedBuilder embed) {
        MessageEmbed.AuthorInfo author = Embeds.read(embed).getAuthor();
        return author == null ? null : author.getIconUrl();
    }

    @Property.Setter("author icon")
    public static void setAuthorIcon(EmbedBuilder embed, @Nullable String value) {
        Embeds.setAuthorIcon(embed, value);
    }

    @Property("author url")
    @Documentation(
            name = "Embed Author URL",
            description = "The author URL of the embed.",
            examples = "set author url of {_embed} to \"https://disky.me\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String authorUrl(EmbedBuilder embed) {
        MessageEmbed.AuthorInfo author = Embeds.read(embed).getAuthor();
        return author == null ? null : author.getUrl();
    }

    @Property.Setter("author url")
    public static void setAuthorUrl(EmbedBuilder embed, @Nullable String value) {
        Embeds.setAuthorUrl(embed, value);
    }

    @Property("footer")
    @Documentation(
            name = "Embed Footer",
            description = "The footer text of the embed.",
            examples = "set footer of {_embed} to \"Powered by DiSky\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String footer(EmbedBuilder embed) {
        return Embeds.footerText(embed);
    }

    @Property.Setter("footer")
    public static void setFooter(EmbedBuilder embed, @Nullable String value) {
        Embeds.setFooterText(embed, value);
    }

    @Property("footer icon")
    @Documentation(
            name = "Embed Footer Icon",
            description = "The footer icon URL of the embed.",
            examples = "set footer icon of {_embed} to \"https://disky.me/icon.png\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String footerIcon(EmbedBuilder embed) {
        MessageEmbed.Footer footer = Embeds.read(embed).getFooter();
        return footer == null ? null : footer.getIconUrl();
    }

    @Property.Setter("footer icon")
    public static void setFooterIcon(EmbedBuilder embed, @Nullable String value) {
        Embeds.setFooterIcon(embed, value);
    }

    @Property("image")
    @Documentation(
            name = "Embed Image",
            description = "The image URL of the embed.",
            examples = "set image of {_embed} to \"https://disky.me/banner.png\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String image(EmbedBuilder embed) {
        MessageEmbed.ImageInfo image = Embeds.read(embed).getImage();
        return image == null ? null : image.getUrl();
    }

    @Property.Setter("image")
    public static void setImage(EmbedBuilder embed, @Nullable String value) {
        embed.setImage(value);
    }

    @Property("thumbnail")
    @Documentation(
            name = "Embed Thumbnail",
            description = "The thumbnail URL of the embed.",
            examples = "set thumbnail of {_embed} to \"https://disky.me/thumb.png\"",
            since = "5.0.0-a1"
    )
    public static @Nullable String thumbnail(EmbedBuilder embed) {
        MessageEmbed.Thumbnail thumbnail = Embeds.read(embed).getThumbnail();
        return thumbnail == null ? null : thumbnail.getUrl();
    }

    @Property.Setter("thumbnail")
    public static void setThumbnail(EmbedBuilder embed, @Nullable String value) {
        embed.setThumbnail(value);
    }

    @Property("timestamp")
    @Documentation(
            name = "Embed Timestamp",
            description = "The timestamp shown in the embed's footer.",
            examples = "set timestamp of {_embed} to now",
            since = "5.0.0-a1"
    )
    public static @Nullable Date timestamp(EmbedBuilder embed) {
        return Conversions.date(Embeds.read(embed).getTimestamp());
    }

    @Property.Setter("timestamp")
    public static void setTimestamp(EmbedBuilder embed, @Nullable Date value) {
        embed.setTimestamp(value == null ? null : Instant.ofEpochMilli(value.getTime()));
    }

    @Property("fields")
    @Documentation(
            name = "Embed Fields",
            description = {"The fields of the embed. 'set' replaces the whole list, 'add' appends and 'delete' "
                    + "empties it.",
                "'remove' takes a field (the first one with the same name, value and inline flag) or a name "
                    + "(every field called exactly so)."},
            examples = {
                "set {_fields::*} to fields of {_embed}",
                "add (a new field named \"Ping\" with value \"42ms\") to fields of {_embed}",
                "remove \"Ping\" from fields of {_embed}",
                "set fields of {_copy} to fields of {_embed}",
                "delete fields of {_embed}"
            },
            since = "5.0.0-a1"
    )
    public static List<MessageEmbed.Field> fields(EmbedBuilder embed) {
        return embed.getFields();
    }

    @Property.Setter("fields")
    public static void setFields(EmbedBuilder embed, MessageEmbed.Field[] values) {
        embed.clearFields();
        for (MessageEmbed.Field field : values)
            embed.addField(field);
    }

    @Property.Adder("fields")
    public static void addField(EmbedBuilder embed, MessageEmbed.Field value) {
        embed.addField(value);
    }

    @Property.Remover("fields")
    public static void removeField(EmbedBuilder embed, Object value) {
        Embeds.removeField(embed, value);
    }

    @Property("json")
    @Documentation(
            name = "Embed JSON",
            description = "The embed written as Discord's JSON, the format embed generators use. 'color' is an integer.",
            examples = {
                "set {_json} to json of {_embed}",
                "set {_copy} to a new embed from json {_json}"
            },
            since = "5.0.0-b3"
    )
    public static String json(EmbedBuilder embed) {
        return Embeds.toJson(embed);
    }

    @New("[a[n]|the] [new] [discord] [message] embed (from|of) [the] json %string%")
    @Documentation(
            name = "Embed From JSON",
            description = {"A new embed read from JSON: a bare embed object, or an object with an 'embed' or "
                    + "'embeds' key (the first one is taken), as written by embed generators.",
                "'color' is an integer. Invalid JSON raises an error and gives no embed."},
            examples = "set {_embed} to a new embed from json \"{\"\"title\"\": \"\"Hi\"\", \"\"color\"\": 16711680}\"",
            since = "5.0.0-b3"
    )
    public static EmbedBuilder embedFromJson(String json) {
        return Embeds.fromJson(json);
    }

    @New("[a] new [discord] [message] embed (from|using|based on) [the] [embed] template [named] %string%")
    @Documentation(
            name = "Embed From Template",
            description = {"A new embed copied from a registered template (name is case-insensitive). Changing it "
                    + "does not change the template.",
                "An unknown name raises an error and gives no embed."},
            examples = {
                "set {_embed} to a new embed from template \"default\"",
                "set title of {_embed} to \"Welcome\""
            },
            since = "5.0.0-b3"
    )
    public static EmbedBuilder embedFromTemplate(String name) {
        return EmbedTemplates.create(name);
    }
}
