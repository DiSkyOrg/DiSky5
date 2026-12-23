package net.itsthesky.disky5.command;

import net.itsthesky.disky5.command.CommandInput.Sub;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommandInputTest {

    private static final List<String> BOTS = List.of("test-bot", "My Music Bot", "my other bot");

    private static CommandInput parse(String line) {
        return CommandInput.parse(line.isEmpty() ? new String[0] : line.split(" "));
    }

    @Test
    void parsesSubcommandsIgnoringCase() {
        assertThat(parse("").sub()).isEqualTo(Sub.HELP);
        assertThat(parse("INFO").sub()).isEqualTo(Sub.INFO);
        assertThat(parse("reload").sub()).isEqualTo(Sub.RELOAD);
        assertThat(parse("unknown")).isEqualTo(new CommandInput(Sub.UNKNOWN, "unknown"));
        assertThat(parse("nope x")).isEqualTo(new CommandInput(Sub.UNKNOWN, "nope"));
    }

    @Test
    void aBotNameKeepsItsSpaces() {
        assertThat(parse("bot My Music Bot")).isEqualTo(new CommandInput(Sub.BOT, "My Music Bot"));
        assertThat(parse("bot")).isEqualTo(new CommandInput(Sub.BOT, ""));
    }

    @Test
    void completesSubcommands() {
        assertThat(CommandInput.complete(new String[]{""}, BOTS))
            .containsExactly("help", "info", "bots", "bot", "reload", "debug");
        assertThat(CommandInput.complete(new String[]{"bo"}, BOTS)).containsExactly("bots", "bot");
        assertThat(CommandInput.complete(new String[]{"info", ""}, BOTS)).isEmpty();
    }

    @Test
    void completesABotNameWordByWord() {
        assertThat(CommandInput.complete(new String[]{"bot", "my"}, BOTS))
            .containsExactly("My Music Bot", "my other bot");
        assertThat(CommandInput.complete(new String[]{"bot", "my", "m"}, BOTS)).containsExactly("Music Bot");
        assertThat(CommandInput.complete(new String[]{"bot", "my", "other", ""}, BOTS)).containsExactly("bot");
    }
}
