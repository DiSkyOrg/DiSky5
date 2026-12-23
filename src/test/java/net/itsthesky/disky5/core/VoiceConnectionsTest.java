package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VoiceConnectionsTest {

    private final AudioChannel channel = mock(AudioChannel.class);
    private final Member self = mock(Member.class);

    @BeforeEach
    void allowedToConnect() {
        when(channel.getName()).thenReturn("lounge");
        when(self.hasPermission(channel, Permission.VIEW_CHANNEL, Permission.VOICE_CONNECT)).thenReturn(true);
    }

    @Test
    void refusesAChannelTheBotCannotJoin() {
        when(self.hasPermission(channel, Permission.VIEW_CHANNEL, Permission.VOICE_CONNECT)).thenReturn(false);

        assertThat(VoiceConnections.refusal(channel, self)).contains("Connect", "lounge");
    }

    @Test
    void refusesAFullChannel() {
        full();

        assertThat(VoiceConnections.refusal(channel, self)).contains("full", "1/1");
    }

    @Test
    void acceptsAFullChannelWithMoveMembers() {
        full();
        when(self.hasPermission(channel, Permission.VOICE_MOVE_OTHERS)).thenReturn(true);

        assertThat(VoiceConnections.refusal(channel, self)).isNull();
    }

    @Test
    void acceptsAFullChannelTheBotIsAlreadyIn() {
        when(channel.getUserLimit()).thenReturn(1);
        when(channel.getMembers()).thenReturn(List.of(self));

        assertThat(VoiceConnections.refusal(channel, self)).isNull();
    }

    @Test
    void acceptsAChannelWithoutLimit() {
        assertThat(VoiceConnections.refusal(channel, self)).isNull();
    }

    @Test
    void waitsUntilDoneOrTimesOut() {
        AtomicInteger calls = new AtomicInteger();

        assertThat(VoiceConnections.waitFor(() -> calls.incrementAndGet() == 3, Duration.ofSeconds(5))).isTrue();
        assertThat(calls).hasValue(3);
        assertThat(VoiceConnections.waitFor(() -> false, Duration.ofMillis(100))).isFalse();
    }

    private void full() {
        when(channel.getUserLimit()).thenReturn(1);
        when(channel.getMembers()).thenReturn(List.of(mock(Member.class)));
    }
}
