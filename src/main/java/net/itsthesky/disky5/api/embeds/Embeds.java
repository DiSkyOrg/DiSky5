package net.itsthesky.disky5.api.embeds;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.utils.data.DataArray;
import net.dv8tion.jda.api.utils.data.DataObject;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public final class Embeds {

    // A zero-width space, what DiSky puts where Discord wants a text the script never gave.
    private static final String BLANK = Character.toString(0x200B);
    private static final List<String> KEYS = List.of("title", "url", "description", "color", "timestamp",
            "footer", "image", "thumbnail", "author", "fields");

    private Embeds() {}

    // EmbedBuilder has no getters and build() refuses an empty or oversized embed. A copy holding one
    // blank field instead of the description and fields is always accepted and keeps everything else.
    public static MessageEmbed read(EmbedBuilder embed) {
        EmbedBuilder copy = new EmbedBuilder(embed);
        copy.setDescription(null).clearFields().addBlankField(false);
        return copy.build();
    }

    public static EmbedBuilder fromJson(String json) {
        try {
            DataObject embed = unwrap(DataObject.fromJson(json));
            if (!embed.keys().isEmpty() && Collections.disjoint(embed.keys(), KEYS))
                throw new IllegalArgumentException("no embed property (title, description, fields, ...) was found");
            return EmbedBuilder.fromData(clean(embed));
        } catch (RuntimeException ex) {
            String reason = String.valueOf(ex.getMessage()).lines().findFirst().orElse("unknown error")
                    .replaceFirst("^[\\w.$]+Exception: ", "");
            throw new IllegalArgumentException("cannot create an embed from this JSON: " + reason
                    + " (expected an embed object, or an object with an 'embed' or 'embeds' key, "
                    + "with 'color' as an integer)");
        }
    }

    public static String toJson(EmbedBuilder embed) {
        DataObject data = read(embed).toData();
        data.remove("fields");
        if (!embed.getDescriptionBuilder().isEmpty())
            data.put("description", embed.getDescriptionBuilder().toString());
        if (!embed.getFields().isEmpty()) {
            DataArray fields = DataArray.empty();
            for (MessageEmbed.Field field : embed.getFields())
                fields.add(DataObject.empty()
                        .put("name", field.getName())
                        .put("value", field.getValue())
                        .put("inline", field.isInline()));
            data.put("fields", fields);
        }
        return data.toString();
    }

    public static void setTitle(EmbedBuilder embed, @Nullable String title) {
        embed.setTitle(title, title == null ? null : read(embed).getUrl());
    }

    public static @Nullable String authorName(EmbedBuilder embed) {
        MessageEmbed.AuthorInfo author = read(embed).getAuthor();
        return author == null || BLANK.equals(author.getName()) ? null : author.getName();
    }

    public static void setAuthorName(EmbedBuilder embed, @Nullable String name) {
        MessageEmbed.AuthorInfo author = read(embed).getAuthor();
        if (name == null || author == null)
            embed.setAuthor(name);
        else
            embed.setAuthor(name, author.getUrl(), author.getIconUrl());
    }

    public static void setAuthorUrl(EmbedBuilder embed, @Nullable String url) {
        MessageEmbed.AuthorInfo author = read(embed).getAuthor();
        setAuthor(embed, authorName(embed), url, author == null ? null : author.getIconUrl());
    }

    public static void setAuthorIcon(EmbedBuilder embed, @Nullable String icon) {
        MessageEmbed.AuthorInfo author = read(embed).getAuthor();
        setAuthor(embed, authorName(embed), author == null ? null : author.getUrl(), icon);
    }

    private static void setAuthor(EmbedBuilder embed, @Nullable String name, @Nullable String url,
                                  @Nullable String icon) {
        if (name == null && (url != null || icon != null))
            name = BLANK;
        embed.setAuthor(name, url, icon);
    }

    public static @Nullable String footerText(EmbedBuilder embed) {
        MessageEmbed.Footer footer = read(embed).getFooter();
        return footer == null || BLANK.equals(footer.getText()) ? null : footer.getText();
    }

    public static void setFooterText(EmbedBuilder embed, @Nullable String text) {
        MessageEmbed.Footer footer = read(embed).getFooter();
        embed.setFooter(text, footer == null ? null : footer.getIconUrl());
    }

    public static void setFooterIcon(EmbedBuilder embed, @Nullable String icon) {
        String text = footerText(embed);
        embed.setFooter(text == null && icon != null ? BLANK : text, icon);
    }

    public static void removeField(EmbedBuilder embed, Object value) {
        if (value instanceof MessageEmbed.Field field)
            embed.getFields().remove(field);
        else if (value instanceof String name)
            embed.getFields().removeIf(field -> name.strip().equals(field.getName()));
        else
            throw new IllegalArgumentException("only an embed field or a field name can be removed from the fields");
    }

    private static DataObject unwrap(DataObject root) {
        if (!root.isNull("embeds")) {
            DataArray embeds = root.getArray("embeds");
            if (embeds.isEmpty())
                throw new IllegalArgumentException("the 'embeds' list is empty");
            return embeds.getObject(0);
        }
        return root.isNull("embed") ? root : root.getObject("embed");
    }

    // Embed generators write "" for what was left out, which JDA rejects for titles and URLs.
    private static DataObject clean(DataObject embed) {
        dropBlanks(embed);
        for (String key : List.of("image", "thumbnail")) {
            embed.optObject(key).ifPresent(media -> {
                if (media.getString("url", "").isBlank())
                    embed.remove(key);
            });
        }
        requireText(embed, "author", "name");
        requireText(embed, "footer", "text");
        return embed;
    }

    private static void requireText(DataObject embed, String key, String textKey) {
        embed.optObject(key).ifPresent(part -> {
            dropBlanks(part);
            if (part.keys().isEmpty())
                embed.remove(key);
            else if (!part.hasKey(textKey))
                part.put(textKey, BLANK);
        });
    }

    private static void dropBlanks(DataObject data) {
        for (String key : List.copyOf(data.keys()))
            if (data.opt(key).map(value -> value instanceof String text && text.isBlank()).orElse(true))
                data.remove(key);
    }
}
