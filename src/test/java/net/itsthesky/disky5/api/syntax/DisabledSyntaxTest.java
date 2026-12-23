package net.itsthesky.disky5.api.syntax;

import ch.njol.skript.lang.SyntaxElement;
import net.itsthesky.disky5.generated.GeneratedSyntaxManifest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skriptlang.skript.registration.SyntaxRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DisabledSyntaxTest {

    private static final String PKG = "net.itsthesky.disky5.generated.";

    private final DiSkySyntaxRegistry registry = DiSkySyntaxRegistry.INSTANCE;

    @BeforeEach
    void fill() {
        registry.clear();
        GeneratedSyntaxManifest.register();
    }

    @AfterEach
    void clear() {
        registry.clear();
    }

    private DisabledSyntax.Resolution resolve(String... references) {
        return DisabledSyntax.resolve(List.of(references), registry.snapshot("test", "0"));
    }

    @Test
    void everyGeneratedSyntaxNamesAClassThatExists() throws ClassNotFoundException {
        SyntaxManifest manifest = registry.snapshot("test", "0");
        List<SyntaxInfo> all = new ArrayList<>(manifest.core());
        manifest.entities().forEach(entity -> all.addAll(entity.syntaxes()));
        all.addAll(manifest.events());

        for (SyntaxInfo syntax : all) {
            if (syntax.element() == null)
                assertThat(syntax.shared()).as(syntax.id()).isTrue();
            else
                // Not initialized: the static block of a generated class registers into Skript.
                Class.forName(syntax.element(), false, getClass().getClassLoader());
        }
    }

    @Test
    void resolvesEntityCoreAndEventReferences() {
        DisabledSyntax.Resolution resolution = resolve(
            "bot#token", "member#kick", "core#destroy", "core/effects#post", "events#button-click");

        assertThat(resolution.warnings()).isEmpty();
        assertThat(resolution.elements()).containsExactlyInAnyOrder(PKG + "PropBotToken", PKG + "EffKick",
            PKG + "EffDestroy", PKG + "EffPost", PKG + "events.GeneratedEvt_ButtonClick");
    }

    @Test
    void aSharedSyntaxIsOnlyDisabledAsAWhole() {
        DisabledSyntax.Resolution one = resolve("button#label");

        assertThat(one.elements()).isEmpty();
        assertThat(one.references()).isEmpty();
        assertThat(one.warnings()).singleElement().asString().contains("*#label");

        DisabledSyntax.Resolution all = resolve("*#label");

        assertThat(all.warnings()).isEmpty();
        assertThat(all.elements()).containsExactly(PKG + "PropMultiLabel");
    }

    @Test
    void aSharedPropertyOfItsOwnCanBeDisabledButNotOneSkriptOwns() {
        assertThat(resolve("*#online-status").elements()).containsExactly(PKG + "GeneratedPropExpr_OnlineStatus");

        DisabledSyntax.Resolution name = resolve("*#name");

        assertThat(name.elements()).isEmpty();
        assertThat(name.warnings()).isNotEmpty().allMatch(w -> w.contains("Skript itself owns"));
    }

    @Test
    void anUnknownReferenceGetsASuggestion() {
        assertThat(resolve("member#kik").warnings()).singleElement().asString().contains("'member#kick'");
        assertThat(resolve("events#buton-click").warnings()).singleElement().asString()
            .contains("'events#button-click'");
        assertThat(resolve("kick").warnings()).singleElement().asString().contains("entity#syntax");
    }

    @Test
    void applyingUnregistersFromSkriptAndFromTheManifest() {
        registry.addSyntax(null, SyntaxInfo.builder().id("effect-x").name("x")
            .element(Manual.class.getName()).build());
        org.skriptlang.skript.registration.SyntaxInfo<?> removed = info(Manual.class);
        org.skriptlang.skript.registration.SyntaxInfo<?> kept = info(Other.class);
        SyntaxRegistry skript = mock(SyntaxRegistry.class);
        when(skript.elements()).thenReturn(List.of(removed, kept));

        DisabledSyntax.apply(List.of("core#effect-x"), skript, registry, Logger.getAnonymousLogger());

        verify(skript).unregister(removed);
        verify(skript, never()).unregister(kept);
        assertThat(registry.snapshot("test", "0").core()).noneMatch(s -> s.id().equals("effect-x"));
        assertThat(DisabledSyntax.applied().references()).containsExactly("core#effect-x");
    }

    private static org.skriptlang.skript.registration.SyntaxInfo<?> info(Class<? extends SyntaxElement> type) {
        org.skriptlang.skript.registration.SyntaxInfo<?> info = mock(org.skriptlang.skript.registration.SyntaxInfo.class);
        doReturn(type).when(info).type();
        return info;
    }

    private abstract static class Manual implements SyntaxElement {}

    private abstract static class Other implements SyntaxElement {}
}
