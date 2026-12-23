package net.itsthesky.disky5.core;

import net.dv8tion.jda.api.audio.dave.DaveProtocolCallbacks;
import net.dv8tion.jda.api.audio.dave.DaveSession;
import net.dv8tion.jda.api.audio.dave.DaveSessionFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;

class DaveSupportTest {

    @Test
    void nativeFactoryLoadsOnThisPlatform() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        boolean desktop = os.startsWith("windows") || os.startsWith("linux");
        boolean knownArch = List.of("amd64", "x86_64", "aarch64", "arm64").contains(arch);
        assumeTrue(os.startsWith("mac") || desktop && knownArch, "no DAVE native for " + os + " " + arch);

        DaveSessionFactory factory = DaveSupport.nativeFactory();

        DaveSession session = factory.createDaveSession(mock(DaveProtocolCallbacks.class), 1L, 2L);
        assertThat(session.getMaxProtocolVersion()).isPositive();
        session.destroy();
    }

    @Test
    void aFailedLoadWarnsOnceWithTheRootCause() {
        List<String> warnings = new ArrayList<>();
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override public void publish(LogRecord record) { warnings.add(record.getMessage()); }
            @Override public void flush() {}
            @Override public void close() {}
        });

        DaveSessionFactory factory = DaveSupport.load(() -> {
            throw new RuntimeException("wrapper", new UnsatisfiedLinkError("no dave-jvm here"));
        }, logger);

        assertThat(factory).isNull();
        assertThat(warnings).singleElement().asString()
            .contains("Voice is unavailable", "no dave-jvm here");
    }
}
