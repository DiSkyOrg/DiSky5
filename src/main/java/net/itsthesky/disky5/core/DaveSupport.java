package net.itsthesky.disky5.core;

import moe.kyokobot.libdave.NativeDaveFactory;
import moe.kyokobot.libdave.jda.LDJDADaveSessionFactory;
import net.dv8tion.jda.api.audio.AudioModuleConfig;
import net.dv8tion.jda.api.audio.dave.DaveSessionFactory;
import net.itsthesky.disky5.DiSky5;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;
import java.util.logging.Logger;

public final class DaveSupport {

    private static @Nullable DaveSessionFactory factory;
    private static boolean initialized;

    private DaveSupport() {}

    // Loads the native library on the first call: never call this from the main thread.
    public static synchronized AudioModuleConfig audioModuleConfig() {
        if (!initialized) {
            factory = load(DaveSupport::nativeFactory, DiSky5.getInstance().getLogger());
            initialized = true;
        }
        AudioModuleConfig config = new AudioModuleConfig();
        return factory == null ? config : config.withDaveSessionFactory(factory);
    }

    public static synchronized boolean isUnavailable() {
        return initialized && factory == null;
    }

    static DaveSessionFactory nativeFactory() {
        // The constructor loads nothing: without this check a missing library only fails inside a voice connection.
        NativeDaveFactory.ensureAvailable();
        return new LDJDADaveSessionFactory(new NativeDaveFactory());
    }

    static @Nullable DaveSessionFactory load(Supplier<DaveSessionFactory> loader, Logger logger) {
        try {
            return loader.get();
        } catch (Throwable t) {
            Throwable cause = t;
            while (cause.getCause() != null)
                cause = cause.getCause();
            logger.warning("Voice is unavailable: the DAVE encryption library cannot be loaded on this system ("
                + cause + "). Connecting to a voice channel will fail, everything else works.");
            return null;
        }
    }
}
