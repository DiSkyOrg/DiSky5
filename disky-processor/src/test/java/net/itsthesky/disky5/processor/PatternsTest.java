package net.itsthesky.disky5.processor;

import com.google.testing.compile.Compilation;
import org.junit.jupiter.api.Test;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static net.itsthesky.disky5.processor.ProcessorTestSupport.compile;
import static net.itsthesky.disky5.processor.ProcessorTestSupport.descriptor;

class PatternsTest {

    @Test
    void aFactoryAcceptsTheArticleWithoutNew() {
        Compilation compilation = compile(descriptor("RoleActionType",
            "@SkriptType(name = \"roleaction\", jda = RoleAction.class)",
            "public final class RoleActionType {",
            "  @New(\"[a] new role builder in %guild%\")",
            "  public static RoleAction create(Guild guild) { return guild.createRole(); }",
            "}"));

        assertThat(compilation).succeeded();
        assertThat(compilation).generatedSourceFile("d.generated.NewExpr_Create")
            .contentsAsUtf8String().contains("\"(a|an|[a] new) role builder in %guild%\"");
    }

    @Test
    void aPropertyAcceptsTheDiscordPrefix() {
        Compilation compilation = compile(descriptor("RoleType",
            "@SkriptType(name = \"role\", jda = Role.class)",
            "public final class RoleType {",
            "  @Property(\"hoisted\") public static Boolean hoisted(Role r) { return r.isHoisted(); }",
            "}"));

        assertThat(compilation).succeeded();
        assertThat(compilation).generatedSourceFile("d.generated.PropRoleHoisted")
            .contentsAsUtf8String().contains("\"[discord] hoisted\"");
    }

    @Test
    void thePrefixIsLeftOutWhenItNamesAnotherProperty() {
        Compilation compilation = compile(
            descriptor("RoleType",
                "@SkriptType(name = \"role\", jda = Role.class)",
                "public final class RoleType {",
                "  @Property(\"owner\") public static String owner(Role r) { return r.getId(); }",
                "}"),
            descriptor("GuildType",
                "@SkriptType(name = \"guild\", jda = Guild.class)",
                "public final class GuildType {",
                "  @Property(\"discord owner\") public static String owner(Guild g) { return g.getOwnerId(); }",
                "}"));

        assertThat(compilation).succeeded();
        assertThat(compilation).generatedSourceFile("d.generated.PropRoleOwner")
            .contentsAsUtf8String().doesNotContain("[discord]");
        assertThat(compilation).generatedSourceFile("d.generated.PropGuildDiscordOwner")
            .contentsAsUtf8String().doesNotContain("[discord]");
    }

    @Test
    void aUnionPropertyAcceptsSeveralEntities() {
        Compilation compilation = compile(
            descriptor("RoleType",
                "@SkriptType(name = \"role\", jda = Role.class)",
                "public final class RoleType {",
                "  @Property(\"label\") public static String label(Role r) { return r.getName(); }",
                "}"),
            descriptor("GuildType",
                "@SkriptType(name = \"guild\", jda = Guild.class)",
                "public final class GuildType {",
                "  @Property(\"label\") public static String label(Guild g) { return g.getName(); }",
                "}"));

        assertThat(compilation).generatedSourceFile("net.itsthesky.disky5.generated.PropMultiLabel")
            .contentsAsUtf8String().contains("[the] [discord] label of %guilds/roles%");
    }

    @Test
    void aDirectAdderBecomesTheChangerOfItsType() {
        Compilation compilation = compile(descriptor("RoleType",
            "@SkriptType(name = \"role\", jda = Role.class)",
            "public final class RoleType {",
            "  @DirectAdder public static void add(Role r, Object value) {}",
            "}"));

        assertThat(compilation).generatedSourceFile("net.itsthesky.disky5.generated.GeneratedTypes")
            .contentsAsUtf8String().contains("new DirectChanger<Role>(RoleType::add)");
    }

    @Test
    void aDirectAdderMustTakeAnObject() {
        Compilation compilation = compile(descriptor("RoleType",
            "@SkriptType(name = \"role\", jda = Role.class)",
            "public final class RoleType {",
            "  @DirectAdder public static void add(Role r, String value) {}",
            "}"));

        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("must be static and take (owner, Object value)");
    }
}
