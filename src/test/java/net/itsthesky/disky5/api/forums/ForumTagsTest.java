package net.itsthesky.disky5.api.forums;

import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.forums.BaseForumTag;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.entities.channel.forums.ForumTagData;
import net.dv8tion.jda.api.entities.channel.unions.IThreadContainerUnion;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

class ForumTagsTest {

    private static ForumTag tag(long id, String name) {
        ForumTag tag = mock(ForumTag.class);
        lenient().when(tag.getIdLong()).thenReturn(id);
        lenient().when(tag.getId()).thenReturn(Long.toString(id));
        lenient().when(tag.getName()).thenReturn(name);
        return tag;
    }

    private final ForumTag help = tag(1, "help");
    private final ForumTag bug = tag(2, "bug");

    private static List<String> names(List<? extends BaseForumTag> tags) {
        return tags.stream().map(BaseForumTag::getName).toList();
    }

    @Test
    void addingKeepsTheExistingTagsAndCreatesTheNewOnes() {
        List<BaseForumTag> result = ForumTags.editAvailable(List.of(help), ForumTags.Change.ADD,
            new Object[]{help, "idea", new ForumTagData("staff").setModerated(true)});

        assertThat(names(result)).containsExactly("help", "idea", "staff");
        assertThat(result.get(0)).isSameAs(help);
        assertThat(result.get(2).isModerated()).isTrue();
    }

    @Test
    void aTagOfAnotherForumIsCopiedWithoutItsId() {
        List<BaseForumTag> result = ForumTags.editAvailable(List.of(help), ForumTags.Change.ADD,
            new Object[]{tag(99, "solved")});

        assertThat(result.get(1)).isInstanceOf(ForumTagData.class);
        assertThat(result.get(1).toData().hasKey("id")).isFalse();
    }

    @Test
    void aSecondTagWithTheSameNameIsRefused() {
        assertThatThrownBy(() -> ForumTags.editAvailable(List.of(help), ForumTags.Change.ADD,
            new Object[]{new ForumTagData("Help")}))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("two tags named");
    }

    @Test
    void settingByNameKeepsTheExistingTag() {
        assertThat(ForumTags.editAvailable(List.of(help, bug), ForumTags.Change.SET, new Object[]{"BUG"}))
            .containsExactly(bug);
    }

    @Test
    void removingAcceptsATagANameOrAnId() {
        ForumTag idea = tag(3, "idea");
        List<BaseForumTag> result = ForumTags.editAvailable(List.of(help, bug, idea), ForumTags.Change.REMOVE,
            new Object[]{help, "Bug", "3", "unknown"});

        assertThat(result).isEmpty();
    }

    @Test
    void aForumHasAtMostTwentyTags() {
        Object[] values = new Object[21];
        for (int i = 0; i < values.length; i++) values[i] = "tag" + i;

        assertThatThrownBy(() -> ForumTags.editAvailable(List.of(), ForumTags.Change.SET, values))
            .hasMessageContaining("20 tags at most");
    }

    @Test
    void appliedTagsAreResolvedByNameOrId() {
        assertThat(ForumTags.editApplied(List.of(help, bug), List.of(help), ForumTags.Change.ADD,
            new Object[]{"2", "HELP"})).containsExactly(help, bug);
        assertThat(ForumTags.editApplied(List.of(help, bug), List.of(help, bug), ForumTags.Change.REMOVE,
            new Object[]{bug})).containsExactly(help);
    }

    @Test
    void aPostHasAtMostFiveTags() {
        List<ForumTag> available = new ArrayList<>();
        for (int i = 1; i <= 6; i++) available.add(tag(i, "tag" + i));

        assertThatThrownBy(() -> ForumTags.editApplied(available, List.of(), ForumTags.Change.SET, available.toArray()))
            .hasMessageContaining("5 tags at most");
    }

    @Test
    void aTagTheForumDoesNotOfferCannotBeApplied() {
        for (Object value : new Object[]{"missing", new ForumTagData("help"), tag(99, "help")})
            assertThatThrownBy(() -> ForumTags.editApplied(List.of(help), List.of(), ForumTags.Change.ADD,
                new Object[]{value}))
                .hasMessageContaining("the forum has no tag").hasMessageContaining("its tags are help");
    }

    @Test
    void aThreadOutsideAForumHasNoAppliedTags() {
        ThreadChannel thread = mock(ThreadChannel.class);
        IThreadContainerUnion parent = mock(IThreadContainerUnion.class, withSettings().extraInterfaces(TextChannel.class));
        lenient().when(thread.getParentChannel()).thenReturn(parent);

        assertThat(ForumTags.applied(thread)).isEmpty();
    }
}
