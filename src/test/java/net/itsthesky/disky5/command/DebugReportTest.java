package net.itsthesky.disky5.command;

import net.itsthesky.disky5.core.Bot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DebugReportTest {

    // Shaped like a bot token without being one.
    private static final String TOKEN = "A".repeat(26) + "." + "B".repeat(6) + "." + "C".repeat(38);

    @Test
    void aBotIsDescribedWithoutItsToken() {
        Bot bot = new Bot();
        bot.setToken("not-token-shaped-secret");

        String report = new DebugReport().bots(List.of(bot))
            .section("Other", List.of("a line repeating not-token-shaped-secret"))
            .render();

        assertThat(report).contains("Intents: ").doesNotContain("not-token-shaped-secret");
    }

    @Test
    void tokensAndWebhookUrlsAreScrubbedFromFreeText() {
        String report = new DebugReport().section("Free text", List.of(
                "name " + TOKEN,
                "https://discord.com/api/webhooks/123456789012345678/abcDEF-ghi_jkl",
                "https://canary.discordapp.com/api/v10/webhooks/1/secret"))
            .render();

        assertThat(report).contains("<token>", "<webhook url>")
            .doesNotContain(TOKEN, "abcDEF", "/secret");
    }
}
