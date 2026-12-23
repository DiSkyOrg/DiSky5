package net.itsthesky.disky5.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InviteCodeTest {

    @Test
    void acceptsACodeOrAnInviteLink() {
        assertThat(Getters.inviteCode("abc123")).isEqualTo("abc123");
        assertThat(Getters.inviteCode(" https://discord.gg/abc123/ ")).isEqualTo("abc123");
        assertThat(Getters.inviteCode("https://discord.com/invite/abc123?event=42")).isEqualTo("abc123");
    }

    @Test
    void refusesAnEmptyCode() {
        assertThatThrownBy(() -> Getters.inviteCode("  "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("not an invite code");
    }
}
