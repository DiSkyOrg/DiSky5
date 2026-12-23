package net.itsthesky.disky5.api.embeds;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.utils.data.DataObject;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmbedsTest {

    private static EmbedBuilder full() {
        return new EmbedBuilder()
                .setTitle("Title", "https://disky.me")
                .setDescription("Description")
                .setColor(0xFF8800)
                .setTimestamp(Instant.parse("2026-01-02T03:04:05Z"))
                .setAuthor("Author", "https://disky.me/a", "https://disky.me/a.png")
                .setFooter("Footer", "https://disky.me/f.png")
                .setImage("https://disky.me/i.png")
                .setThumbnail("https://disky.me/t.png")
                .addField("A", "1", true)
                .addField("B", "2", false);
    }

    @Test
    void jsonRoundTripKeepsEverything() {
        String json = Embeds.toJson(full());
        EmbedBuilder read = Embeds.fromJson(json);

        assertThat(read.build()).isEqualTo(full().build());
        assertThat(DataObject.fromJson(Embeds.toJson(read))).isEqualTo(DataObject.fromJson(json));
        assertThat(DataObject.fromJson(json).getInt("color")).isEqualTo(0xFF8800);
    }

    @Test
    void jsonAcceptsBareAndWrappedEmbeds() {
        for (String json : List.of(
                "{\"title\":\"Hi\",\"color\":255}",
                "{\"content\":\"x\",\"embed\":{\"title\":\"Hi\",\"color\":255}}",
                "{\"content\":null,\"embeds\":[{\"title\":\"Hi\",\"color\":255},{\"title\":\"Other\"}]}")) {
            MessageEmbed embed = Embeds.fromJson(json).build();

            assertThat(embed.getTitle()).isEqualTo("Hi");
            assertThat(embed.getColorRaw()).isEqualTo(255);
        }
    }

    @Test
    void jsonBlanksWrittenByGeneratorsAreIgnored() {
        EmbedBuilder embed = Embeds.fromJson("{\"title\":\"\",\"url\":\"\",\"description\":\"d\","
                + "\"image\":{\"url\":\"\"},\"thumbnail\":{},\"footer\":{\"text\":\"\"},"
                + "\"author\":{\"name\":\"me\",\"url\":\"\",\"icon_url\":\"\"}}");
        MessageEmbed built = embed.build();

        assertThat(built.getTitle()).isNull();
        assertThat(built.getImage()).isNull();
        assertThat(built.getThumbnail()).isNull();
        assertThat(built.getFooter()).isNull();
        assertThat(built.getAuthor().getName()).isEqualTo("me");
    }

    @Test
    void badJsonIsExplained() {
        for (String json : List.of(
                "not json",
                "[1]",
                "{\"content\":\"no embed\"}",
                "{\"embeds\":[]}",
                "{\"title\":\"x\",\"color\":\"#ff0000\"}",
                "{\"title\":\"x\",\"timestamp\":\"yesterday\"}",
                "{\"image\":{\"url\":\"nope\"}}")) {
            assertThatThrownBy(() -> Embeds.fromJson(json))
                    .as(json)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageStartingWith("cannot create an embed from this JSON: ");
        }
    }

    @Test
    void anEmbedJdaRefusesToBuildCanStillBeReadAndExported() {
        EmbedBuilder colorOnly = new EmbedBuilder().setColor(255);
        assertThat(Embeds.read(colorOnly).getColorRaw()).isEqualTo(255);
        assertThat(DataObject.fromJson(Embeds.toJson(colorOnly)).keys()).containsExactly("color");

        EmbedBuilder tooManyFields = new EmbedBuilder();
        for (int i = 0; i < 30; i++)
            tooManyFields.addField("n" + i, "v", false);
        assertThat(DataObject.fromJson(Embeds.toJson(tooManyFields)).getArray("fields").length()).isEqualTo(30);
    }

    @Test
    void settingOnePartOfTheAuthorOrFooterKeepsTheOthers() {
        EmbedBuilder embed = full();
        Embeds.setTitle(embed, "New");
        Embeds.setAuthorName(embed, "Someone");
        Embeds.setAuthorIcon(embed, "https://disky.me/b.png");
        Embeds.setFooterText(embed, "Other");
        MessageEmbed built = embed.build();

        assertThat(built.getUrl()).isEqualTo("https://disky.me");
        assertThat(built.getAuthor().getName()).isEqualTo("Someone");
        assertThat(built.getAuthor().getUrl()).isEqualTo("https://disky.me/a");
        assertThat(built.getAuthor().getIconUrl()).isEqualTo("https://disky.me/b.png");
        assertThat(built.getFooter().getText()).isEqualTo("Other");
        assertThat(built.getFooter().getIconUrl()).isEqualTo("https://disky.me/f.png");
    }

    @Test
    void anIconAloneReadsBackWithoutAName() {
        EmbedBuilder embed = new EmbedBuilder();
        Embeds.setAuthorIcon(embed, "https://disky.me/a.png");
        Embeds.setFooterIcon(embed, "https://disky.me/f.png");
        assertThat(Embeds.authorName(embed)).isNull();
        assertThat(Embeds.footerText(embed)).isNull();

        Embeds.setAuthorIcon(embed, null);
        Embeds.setFooterIcon(embed, null);
        assertThat(embed.isEmpty()).isTrue();
    }

    @Test
    void fieldsAreRemovedByValueOrName() {
        EmbedBuilder embed = new EmbedBuilder()
                .addField("A", "1", true)
                .addField("A", "1", true)
                .addField("B", "2", false)
                .addField("B", "3", false);

        Embeds.removeField(embed, new MessageEmbed.Field("A", "1", false));
        assertThat(embed.getFields()).hasSize(4);
        Embeds.removeField(embed, new MessageEmbed.Field("A", "1", true));
        assertThat(embed.getFields()).hasSize(3);
        Embeds.removeField(embed, "B");
        assertThat(embed.getFields()).extracting(MessageEmbed.Field::getName).containsExactly("A");
        assertThatThrownBy(() -> Embeds.removeField(embed, 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void templatesAndTheEmbedsMadeFromThemAreCopies() {
        EmbedBuilder original = full();
        EmbedTemplates.register("Copy-Test", original);
        original.setTitle("changed").clearFields();

        EmbedBuilder first = EmbedTemplates.create("copy-test");
        first.setDescription("changed").addField("C", "3", false);

        assertThat(EmbedTemplates.create("COPY-TEST").build()).isEqualTo(full().build());

        EmbedTemplates.register("copy-TEST", new EmbedBuilder().setTitle("replaced"));
        assertThat(EmbedTemplates.names()).containsOnlyOnce("copy-TEST").doesNotContain("Copy-Test");

        EmbedTemplates.unregister("Copy-test");
        assertThat(EmbedTemplates.exists("copy-test")).isFalse();
        assertThatThrownBy(() -> EmbedTemplates.create("copy-test"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no embed template named 'copy-test'");
    }
}
