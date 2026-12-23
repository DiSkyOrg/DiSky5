package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.JDA;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.longThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ShardShutdownTest {

    @Test
    void aShardStillBusyAtTheDeadlineIsForced() throws InterruptedException {
        JDA done = mock(JDA.class);
        JDA busy = mock(JDA.class);
        when(done.awaitShutdown(anyLong(), any())).thenReturn(true);
        when(busy.awaitShutdown(anyLong(), any())).thenReturn(false);

        assertThat(ShardShutdown.await(List.of(done, busy), Duration.ofSeconds(5))).isEqualTo(1);

        verify(done, never()).shutdownNow();
        verify(busy).shutdownNow();
        // A zero wait means "forever" to JDA.
        verify(busy).awaitShutdown(longThat(ms -> ms > 0 && ms <= 5000), any(TimeUnit.class));
    }

    @Test
    void aZeroTimeoutDoesNotWait() {
        JDA shard = mock(JDA.class);

        assertThat(ShardShutdown.await(List.of(shard), Duration.ZERO)).isZero();

        verifyNoInteractions(shard);
    }
}
