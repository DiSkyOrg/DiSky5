package net.itsthesky.disky5.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BotUptimeTest {

    @Test
    void aBotThatNeverLoggedInHasNoUptime() {
        assertThat(new Bot().getUptime()).isNull();
    }
}
