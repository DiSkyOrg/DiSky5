package net.itsthesky.disky5.descriptors;

import ch.njol.skript.util.ColorRGB;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.RoleColors;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoleColorsTypeTest {

    private static final ColorRGB RED = ColorRGB.fromRGB(255, 0, 0);
    private static final ColorRGB BLUE = ColorRGB.fromRGB(0, 0, 255);

    @Test
    void buildsTheThreeStyles() {
        RoleColors solid = RoleColorsType.solidColors(RED);
        RoleColors gradient = RoleColorsType.gradientColors(RED, BLUE);
        RoleColors holographic = RoleColorsType.holographicColors();

        assertThat(solid.getPrimaryRaw()).isEqualTo(0xFF0000);
        assertThat(RoleColorsType.solid(solid)).isTrue();
        assertThat(RoleColorsType.gradient(gradient)).isTrue();
        assertThat(gradient.getSecondaryRaw()).isEqualTo(0x0000FF);
        assertThat(RoleColorsType.holographic(holographic)).isTrue();
        assertThat(RoleColorsType.solid(RoleColors.DEFAULT)).isFalse();
    }

    @Test
    void refusesExtraColorsOnAGuildWithoutTheFeature() {
        Guild guild = mock(Guild.class);
        when(guild.getName()).thenReturn("Test");
        when(guild.getFeatures()).thenReturn(Set.of());

        assertThatThrownBy(() -> RoleColorsType.requireSupported(guild, RoleColors.DEFAULT_HOLOGRAPHIC))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ENHANCED_ROLE_COLORS");
        assertThatCode(() -> RoleColorsType.requireSupported(guild, RoleColorsType.solidColors(RED)))
            .doesNotThrowAnyException();

        when(guild.getFeatures()).thenReturn(Set.of("ENHANCED_ROLE_COLORS"));
        assertThatCode(() -> RoleColorsType.requireSupported(guild, RoleColors.DEFAULT_HOLOGRAPHIC))
            .doesNotThrowAnyException();
    }
}
