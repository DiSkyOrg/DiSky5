package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.colorpicker.ColorPicker;
import org.jetbrains.annotations.Nullable;

public final class ColorPickerBuilder implements ModalChildBuilder<ColorPicker> {

    private String id;
    private @Nullable Integer defaultColor;
    private boolean required = true;
    private @Nullable String label;
    private @Nullable String description;
    private int uniqueId;

    public ColorPickerBuilder(String id) {
        this.id = id;
    }

    @Override
    public ColorPicker build() {
        return ColorPicker.of(id).withRequired(required).withDefault(defaultColor);
    }

    public String id() { return id; }
    public void id(String id) { this.id = id; }
    public @Nullable Integer defaultColor() { return defaultColor; }
    public void defaultColor(@Nullable Integer defaultColor) { this.defaultColor = defaultColor; }
    public boolean required() { return required; }
    public void required(boolean required) { this.required = required; }
    @Override public @Nullable String label() { return label; }
    @Override public void label(@Nullable String label) { this.label = label; }
    @Override public @Nullable String description() { return description; }
    @Override public void description(@Nullable String description) { this.description = description; }
    @Override public int uniqueId() { return uniqueId; }
    @Override public void uniqueId(int uniqueId) { this.uniqueId = uniqueId; }

    @Override
    public String toString() {
        return "color picker " + id;
    }
}
