package net.itsthesky.disky5.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DiSkyConfigTest {

    @TempDir
    Path folder;

    private final List<String> warnings = new ArrayList<>();

    @AfterEach
    void reset() {
        DiSkyConfig.set(DiSkyConfig.DEFAULTS);
    }

    private static String bundled() throws IOException {
        try (InputStream in = DiSkyConfigTest.class.getResourceAsStream("/config.yml")) {
            return new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Path file(String content) throws IOException {
        return Files.writeString(folder.resolve("config.yml"), content);
    }

    @Test
    void theBundledFileIsTheDefaultsAndHasNoProblem() throws IOException {
        DiSkyConfig config = DiSkyConfig.read(file(bundled()), "", warnings::add);

        assertThat(config).isEqualTo(DiSkyConfig.DEFAULTS);
        assertThat(warnings).isEmpty();
    }

    @Test
    void aMissingFileIsCreatedFromTheBundledOne() throws IOException {
        Path file = folder.resolve("DiSky/config.yml");

        DiSkyConfig.load(file, bundled(), warnings::add);

        assertThat(Files.readString(file)).isEqualTo(bundled());
        assertThat(DiSkyConfig.get()).isEqualTo(DiSkyConfig.DEFAULTS);
    }

    @Test
    void missingKeysTakeTheirDefaultAndTheFileIsLeftAsItWas() throws IOException {
        String content = "# mine\nerrors:\n  ignored-codes: [50006, '10008']  # keep\n";
        Path file = file(content);

        DiSkyConfig config = DiSkyConfig.read(file, "", warnings::add);

        assertThat(config.ignoredCodes()).containsExactly(50006, 10008);
        assertThat(config.stacktrace()).isTrue();
        assertThat(config.shutdownTimeout()).isEqualTo(5);
        assertThat(Files.readString(file)).isEqualTo(content);
        assertThat(warnings).isEmpty();
    }

    @Test
    void everyValueIsRead() throws IOException {
        DiSkyConfig config = DiSkyConfig.read(file("""
            errors:
              ignored-codes: [50006]
              stacktrace: false
            syntax:
              disabled:
                - member#kick
                - '*#label'
              collision-warnings: false
              readable-token: false
            bots:
              shutdown-timeout: 0
            debug: true
            """), "", warnings::add);

        assertThat(config).isEqualTo(new DiSkyConfig(Set.of(50006), false, List.of("member#kick", "*#label"),
            false, false, 0, true));
        assertThat(warnings).isEmpty();
    }

    @Test
    void anInvalidValueWarnsNamingItsKeyAndFallsBack() throws IOException {
        DiSkyConfig config = DiSkyConfig.read(file("""
            errors:
              ignored-codes: [50006, nope]
              stacktrace: maybe
            syntax:
              disabled: member#kick
              readable-token: 3
            bots:
              shutdown-timeout: -1
            debug: []
            """), "", warnings::add);

        assertThat(config).isEqualTo(new DiSkyConfig(Set.of(50006), true, List.of(), true, true, 5, false));
        assertThat(warnings).hasSize(6)
            .anyMatch(w -> w.contains("'errors.ignored-codes'"))
            .anyMatch(w -> w.contains("'errors.stacktrace' is 'maybe'"))
            .anyMatch(w -> w.contains("'syntax.disabled'"))
            .anyMatch(w -> w.contains("'syntax.readable-token'"))
            .anyMatch(w -> w.contains("'bots.shutdown-timeout'"))
            .anyMatch(w -> w.contains("'debug'"));
    }

    @Test
    void typosAndVersionFourKeysAreReported() throws IOException {
        DiSkyConfig.read(file("ignored-codes: ['50006']\nsyntax:\n  disable: [member#kick]\nbots: 3\n"), "",
            warnings::add);

        assertThat(warnings)
            .anyMatch(w -> w.contains("'syntax.disable'"))
            .anyMatch(w -> w.contains("'errors.ignored-codes'"))
            .anyMatch(w -> w.contains("'bots'"));
    }

    @Test
    void aBrokenFileIsReportedAndNeverOverwritten() throws IOException {
        String broken = "errors:\n  stacktrace: [unclosed\n";
        Path file = file(broken);

        DiSkyConfig.load(file, bundled(), warnings::add);

        assertThat(DiSkyConfig.get()).isEqualTo(DiSkyConfig.DEFAULTS);
        assertThat(Files.readString(file)).isEqualTo(broken);
        assertThat(warnings).singleElement().asString().contains("not valid YAML");
    }

    @Test
    void reloadingABrokenFileKeepsTheRunningConfiguration() throws IOException {
        DiSkyConfig.load(file("debug: true\n"), "", warnings::add);

        assertThat(DiSkyConfig.reload(file("debug: ["), "", warnings::add)).isNull();
        assertThat(DiSkyConfig.get().debug()).isTrue();
    }

    @Test
    void reloadingAppliesEverythingButTheSyntaxSection() throws IOException {
        DiSkyConfig.load(file("debug: false\n"), "", warnings::add);
        Path file = file("errors:\n  stacktrace: false\nsyntax:\n  readable-token: false\n  disabled: [member#kick]\n");

        DiSkyConfig.Reload reload = DiSkyConfig.reload(file, "", warnings::add);

        assertThat(reload.changed()).containsExactly("errors.stacktrace", "syntax.disabled", "syntax.readable-token");
        assertThat(reload.needRestart()).containsExactly("syntax.disabled", "syntax.readable-token");
        assertThat(DiSkyConfig.get().stacktrace()).isFalse();
        assertThat(DiSkyConfig.get().readableToken()).isTrue();
        assertThat(DiSkyConfig.get().disabledSyntax()).isEmpty();
    }
}
