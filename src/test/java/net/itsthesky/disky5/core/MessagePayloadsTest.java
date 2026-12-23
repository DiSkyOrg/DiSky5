package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessagePayloadsTest {

    private static FileUpload file(String name) {
        return FileUpload.fromData(new byte[]{1}, name);
    }

    @Test
    void severalFileUploadsBecomeOneMessage() {
        MessageCreateData data = MessagePayloads.toCreateData(new Object[]{file("a.txt"), file("b.txt")});

        assertThat(data.getContent()).isEmpty();
        assertThat(data.getFiles()).extracting(FileUpload::getName).containsExactly("a.txt", "b.txt");
    }

    @Test
    void aSpoilerFileStaysASpoiler() {
        MessageCreateData data = MessagePayloads.toCreateData((Object) file("a.txt").asSpoiler());

        assertThat(data.getFiles().get(0).toAttachmentData(0).getBoolean("is_spoiler")).isTrue();
    }

    @Test
    void aSingleTextIsTheContent() {
        assertThat(MessagePayloads.toCreateData(new Object[]{"hello"}).getContent()).isEqualTo("hello");
    }

    @Test
    void onlyFileUploadsCanBeSeveralAndTenAtMost() {
        assertThatThrownBy(() -> MessagePayloads.toCreateData(new Object[]{"a", "b"}))
            .hasMessageContaining("only file uploads");
        Object[] eleven = IntStream.range(0, 11).mapToObj(i -> file(i + ".txt")).toArray();
        assertThatThrownBy(() -> MessagePayloads.toCreateData(eleven))
            .hasMessageContaining("10 files at most");
        assertThatThrownBy(() -> MessagePayloads.toCreateData(new Object[0]))
            .hasMessageContaining("nothing to send");
    }
}
