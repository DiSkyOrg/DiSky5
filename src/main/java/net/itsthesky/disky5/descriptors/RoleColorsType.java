package net.itsthesky.disky5.descriptors;

import ch.njol.skript.util.Color;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.RoleColors;
import net.itsthesky.disky5.annotations.Condition;
import net.itsthesky.disky5.annotations.ConditionType;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.core.Conversions;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "rolecolor", jda = RoleColors.class)
public final class RoleColorsType {

    @New("[a] new solid role colo[u]r[s] [(of|with)] %color%")
    @Documentation(
            name = "New Solid Role Color",
            description = "Role colors with a single color, to give to 'role colors of %role%'.",
            examples = "set role colors of {_role} to a new solid role color red",
            since = "5.0.0-b3"
    )
    public static RoleColors solidColors(Color color) {
        return new RoleColors(rgb(color), Role.DEFAULT_COLOR_RAW, Role.DEFAULT_COLOR_RAW);
    }

    @New("[a] new gradient role colo[u]r[s] (from|of) %color% to %color%")
    @Documentation(
            name = "New Gradient Role Color",
            description = "Role colors fading from a first color to a second one. "
                    + "The guild needs the ENHANCED_ROLE_COLORS feature to use them.",
            examples = "set role colors of {_role} to a new gradient role color from red to blue",
            since = "5.0.0-b3"
    )
    public static RoleColors gradientColors(Color first, Color second) {
        return new RoleColors(rgb(first), rgb(second), Role.DEFAULT_COLOR_RAW);
    }

    @New("[a] new holographic role colo[u]r[s]")
    @Documentation(
            name = "New Holographic Role Color",
            description = "Discord's holographic role style, whose three colors are fixed. "
                    + "The guild needs the ENHANCED_ROLE_COLORS feature to use it.",
            examples = "set role colors of {_role} to a new holographic role color",
            since = "5.0.0-b3"
    )
    public static RoleColors holographicColors() {
        return RoleColors.DEFAULT_HOLOGRAPHIC;
    }

    private static int rgb(Color color) {
        return Conversions.awt(color).getRGB() & 0xFFFFFF;
    }

    // Discord silently drops the extra colors on a guild without the feature.
    public static void requireSupported(Guild guild, RoleColors colors) {
        if (colors.getSecondaryRaw() != Role.DEFAULT_COLOR_RAW
                && !guild.getFeatures().contains("ENHANCED_ROLE_COLORS"))
            throw new IllegalStateException("the guild '" + guild.getName() + "' cannot use gradient or "
                    + "holographic role colors (it lacks the ENHANCED_ROLE_COLORS feature); use a solid color");
    }

    @Condition(property = "[a] solid role colo[u]r[s]", type = ConditionType.BE)
    @Documentation(
            name = "Role Color is Solid",
            description = "Whether the role colors are a single color (false when the role has no color). "
                    + "'role color' is required: bare 'is solid' is Skript's block check.",
            examples = "if role colors of {_role} is a solid role color:",
            since = "5.0.0-b3"
    )
    public static boolean solid(RoleColors colors) {
        return colors.isSolid();
    }

    @Condition(property = "[a] gradient [role colo[u]r[s]]", type = ConditionType.BE)
    @Documentation(
            name = "Role Color is Gradient",
            description = "Whether the role colors are a gradient of two colors.",
            examples = "if role colors of {_role} is gradient:",
            since = "5.0.0-b3"
    )
    public static boolean gradient(RoleColors colors) {
        return colors.isGradient();
    }

    @Condition(property = "[a] holographic [role colo[u]r[s]]", type = ConditionType.BE)
    @Documentation(
            name = "Role Color is Holographic",
            description = "Whether the role colors are Discord's holographic style.",
            examples = "if role colors of {_role} is holographic:",
            since = "5.0.0-b3"
    )
    public static boolean holographic(RoleColors colors) {
        return colors.isHolographic();
    }

    @Property("primary color")
    @Documentation(
            name = "Primary Role Color",
            description = "The primary color of a role's colors.",
            examples = "reply with primary color of (colors of event-role)",
            since = "5.0.0-a1"
    )
    public static @Nullable Color primaryColor(RoleColors colors) {
        return Conversions.color(colors.getPrimary());
    }

    @Property("secondary color")
    @Documentation(
            name = "Secondary Role Color",
            description = "The secondary color of a role's colors, or null if the role has no gradient.",
            examples = "reply with secondary color of (colors of event-role)",
            since = "5.0.0-a1"
    )
    public static @Nullable Color secondaryColor(RoleColors colors) {
        return Conversions.color(colors.getSecondary());
    }

    @Property("tertiary color")
    @Documentation(
            name = "Tertiary Role Color",
            description = "The tertiary color of a role's colors, or null if the role is not holographic.",
            examples = "reply with tertiary color of (colors of event-role)",
            since = "5.0.0-a1"
    )
    public static @Nullable Color tertiaryColor(RoleColors colors) {
        return Conversions.color(colors.getTertiary());
    }
}
