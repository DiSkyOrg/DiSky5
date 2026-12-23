package net.itsthesky.disky5.descriptors.builders;

import ch.njol.skript.util.Color;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.RoleColors;
import net.dv8tion.jda.api.requests.RestAction;
import net.dv8tion.jda.api.requests.restaction.RoleAction;
import net.itsthesky.disky5.annotations.Build;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.core.Conversions;
import net.itsthesky.disky5.descriptors.RoleColorsType;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "roleaction", jda = RoleAction.class)
@Documentation(
    name = "Role Builder",
    description = {"A role that does not exist yet: configure it, then create it with 'the build result of'.",
        "Nothing is sent to Discord until then, so setting its properties costs no request."},
    since = "5.0.0-a1")
public final class RoleActionType {

    private RoleActionType() {}

    private static final int MAX_ROLES_PER_GUILD = 250;

    @New("[a] new role builder [(named|with [the] name)] %string% in [the] [guild] %guild%")
    @Documentation(
        name = "New Role Builder",
        description = {"Creates a role builder. The role is only created on Discord once you read "
            + "'the build result of' it, which requires 'await'."},
        examples = {"set {_b} to a new role builder named \"Moderator\" in event-guild",
            "set color of {_b} to orange",
            "set hoisted of {_b} to true",
            "await set {_role} to the build result of {_b}"},
        since = "5.0.0-a1")
    public static RoleAction newRoleBuilder(String name, Guild guild) {
        return guild.createRole().setName(name);
    }

    @New("[a] new role builder (copying|based on|from) [the] [role] %role% in [the] [guild] %guild%")
    @Documentation(
        name = "New Role Builder Copy",
        description = {"Creates a role builder filled with the name, color, permissions, hoisted and mentionable "
            + "settings of an existing role, possibly from another guild. Change what you want, then create it with "
            + "'the build result of', which requires 'await'.",
            "The bot needs every permission it copies."},
        examples = {"set {_b} to a new role builder copying {_role} in event-guild",
            "set name of {_b} to \"Moderator (copy)\"",
            "await set {_copy} to the build result of {_b}"},
        since = "5.0.0-b3")
    public static RoleAction copyRoleBuilder(Role role, Guild guild) {
        return guild.createCopyOfRole(role);
    }

    @Build
    @Documentation(
        name = "Built Role",
        description = {"Creates the role on Discord and returns it. Requires 'await'.",
            "Building the same builder twice creates two roles."},
        examples = {"await set {_role} to the build result of {_b}"},
        since = "5.0.0-a1")
    public static RestAction<Role> build(RoleAction action) {
        if (action.getGuild().getRoles().size() >= MAX_ROLES_PER_GUILD)
            throw new IllegalStateException("this guild already has the maximum of "
                + MAX_ROLES_PER_GUILD + " roles");
        return action;
    }

    @Property.Setter(value = "color", shared = true)
    public static void setColor(RoleAction action, @Nullable Color value) {
        action.setColor(Conversions.awt(value));
    }

    @Property.Setter(value = "role colors", clearable = true)
    @Documentation(
        name = "Role Builder Colors",
        description = {"The colors of the role being built: solid, gradient or holographic. Delete removes them.",
            "Gradient and holographic colors need the ENHANCED_ROLE_COLORS guild feature."},
        examples = {"set role colors of {_b} to a new gradient role color from red to blue"},
        since = "5.0.0-b3")
    public static void setRoleColors(RoleAction action, @Nullable RoleColors colors) {
        if (colors != null)
            RoleColorsType.requireSupported(action.getGuild(), colors);
        action.setColors(colors);
    }

    @Property.Setter("hoisted")
    @Documentation(
        name = "Role Builder Hoisted",
        description = "Whether the role being built is displayed separately in the member list.",
        examples = {"set hoisted of {_b} to true"},
        since = "5.0.0-a1")
    public static void setHoisted(RoleAction action, Boolean value) {
        action.setHoisted(value);
    }

    @Property.Setter("mentionable")
    @Documentation(
        name = "Role Builder Mentionable",
        description = "Whether the role being built can be mentioned by anyone.",
        examples = {"set mentionable of {_b} to false"},
        since = "5.0.0-a1")
    public static void setMentionable(RoleAction action, Boolean value) {
        action.setMentionable(value);
    }
}
