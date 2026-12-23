package net.itsthesky.disky5.api.emotes;

import net.dv8tion.jda.api.entities.Icon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageSourceTest {

    @TempDir
    Path directory;

    @Test
    void buildsAnIconFromAnImageFile() throws IOException {
        Path image = Files.write(directory.resolve("icon.png"),
            new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0});

        Icon icon = ImageSource.icon(image.toString(), ImageSource.MAX_ICON_BYTES, "guild icon");

        assertThat(icon.getEncoding()).startsWith("data:image/png;base64,");
    }

    @Test
    void refusesWhatIsNotAnImage() throws IOException {
        Path text = Files.writeString(directory.resolve("icon.txt"), "hello", StandardCharsets.UTF_8);

        assertThatThrownBy(() -> ImageSource.icon(text.toString(), ImageSource.MAX_ICON_BYTES, "guild icon"))
            .hasMessage("the guild icon is not a PNG, JPEG, GIF or WEBP image");
    }

    @Test
    void refusesAMissingFile() {
        String missing = directory.resolve("missing.png").toString();

        assertThatThrownBy(() -> ImageSource.icon(missing, ImageSource.MAX_ICON_BYTES, "bot avatar"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("does not exist");
    }
}
