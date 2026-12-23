package net.itsthesky.disky5.core;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class IgnoredErrorCodeTest {

    @AfterEach
    void reset() {
        DiSkyConfig.set(DiSkyConfig.DEFAULTS);
    }

    private static ConsoleCommandSender raise(DiSkyConfig config) {
        DiSkyConfig.set(config);
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getPluginManager).thenReturn(mock(PluginManager.class));
            bukkit.when(Bukkit::getConsoleSender).thenReturn(console);
            DiSkyRuntimeHandler.error(new IllegalStateException("boom"));
        }
        return console;
    }

    @Test
    void anIgnoredCodeIsNotPrinted() {
        // -1 is the code of an error Discord did not send, the only kind that can be built without JDA.
        ConsoleCommandSender console = raise(new DiSkyConfig(Set.of(-1), true, List.of(), true, true, 5, false));

        verify(console, never()).sendMessage(contains("boom"));
    }

    @Test
    void theStackTraceCanBeLeftOut() {
        ConsoleCommandSender console = raise(new DiSkyConfig(Set.of(), false, List.of(), true, true, 5, false));

        verify(console).sendMessage(contains("boom"));
        verify(console, never()).sendMessage(contains("IgnoredErrorCodeTest"));
    }
}
