package net.itsthesky.disky5.descriptors.channels;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VoiceStatusTest {

    @Test
    void anAbsentStatusClearsIt() {
        assertThat(VoiceChannelType.statusValue(null)).isEmpty();
    }

    @Test
    void refusesMoreThan500Characters() {
        assertThat(VoiceChannelType.statusValue("a".repeat(500))).hasSize(500);
        assertThatThrownBy(() -> VoiceChannelType.statusValue("a".repeat(501)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("500 characters at most");
    }
}
