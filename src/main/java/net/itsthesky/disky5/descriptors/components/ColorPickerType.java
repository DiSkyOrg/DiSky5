package net.itsthesky.disky5.descriptors.components;

import ch.njol.skript.util.Color;
import net.itsthesky.disky5.annotations.New;
import net.itsthesky.disky5.annotations.Property;
import net.itsthesky.disky5.annotations.SkriptType;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.components.ColorPickerBuilder;
import net.itsthesky.disky5.core.Conversions;
import org.jetbrains.annotations.Nullable;

@SkriptType(name = "colorpicker", jda = ColorPickerBuilder.class, parent = ComponentType.class)
@Documentation(
    name = "Color Picker",
    description = {"An input of a modal letting the user pick a color. Read it in 'on modal received' with "
        + "'value of color picker with id', which gives a color.",
        "It only lives inside a modal and needs a label."},
    since = "5.0.0-b2")
public final class ColorPickerType {

    private ColorPickerType() {}

    @New("[a] new colo[u]r picker [with] [the] id %string% (named|labeled|with [the] label) %string%")
    @Documentation(
        name = "New Color Picker",
        description = "Creates a color picker for a modal, required by default.",
        examples = {"set {_c} to a new color picker with id \"color\" labeled \"Role color\"",
            "set default color of {_c} to red",
            "add {_c} to {_modal}"},
        since = "5.0.0-b2")
    public static ColorPickerBuilder newColorPicker(String id, String label) {
        ColorPickerBuilder picker = new ColorPickerBuilder(id);
        picker.label(label);
        return picker;
    }

    @Property("custom id")
    public static String customId(ColorPickerBuilder picker) {
        return picker.id();
    }

    @Property.Setter("custom id")
    public static void setCustomId(ColorPickerBuilder picker, String value) {
        picker.id(value);
    }

    @Property("label")
    public static @Nullable String label(ColorPickerBuilder picker) {
        return picker.label();
    }

    @Property.Setter("label")
    public static void setLabel(ColorPickerBuilder picker, @Nullable String value) {
        picker.label(value);
    }

    @Property("description")
    public static @Nullable String description(ColorPickerBuilder picker) {
        return picker.description();
    }

    @Property.Setter("description")
    public static void setDescription(ColorPickerBuilder picker, @Nullable String value) {
        picker.description(value);
    }

    @Property("required")
    public static Boolean required(ColorPickerBuilder picker) {
        return picker.required();
    }

    @Property.Setter("required")
    public static void setRequired(ColorPickerBuilder picker, Boolean value) {
        picker.required(Boolean.TRUE.equals(value));
    }

    @Property("default color")
    @Documentation(
        name = "Color Picker Default Color",
        description = "The color selected when the modal opens.",
        examples = {"set default color of {_picker} to red"},
        since = "5.0.0-b2")
    public static @Nullable Color defaultColor(ColorPickerBuilder picker) {
        Integer raw = picker.defaultColor();
        return raw == null ? null : Conversions.color(new java.awt.Color(raw));
    }

    @Property.Setter("default color")
    public static void setDefaultColor(ColorPickerBuilder picker, @Nullable Color value) {
        java.awt.Color awt = Conversions.awt(value);
        picker.defaultColor(awt == null ? null : awt.getRGB() & 0xFFFFFF);
    }
}
