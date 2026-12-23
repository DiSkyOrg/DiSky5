package net.itsthesky.disky5.api.components;

import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.ButtonStyle;
import net.dv8tion.jda.api.components.menu.MenuActionItem;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NewComponentsTest {

    private static MenuItemBuilder item(String id) {
        MenuItemBuilder item = new MenuItemBuilder(MenuActionItem.Style.DEFAULT);
        item.id(id);
        item.label(id);
        return item;
    }

    private static ButtonBuilder button(String id) {
        ButtonBuilder button = new ButtonBuilder(ButtonStyle.PRIMARY);
        button.id(id);
        button.label(id);
        return button;
    }

    private static OverflowMenuBuilder menu() {
        OverflowMenuBuilder menu = new OverflowMenuBuilder();
        menu.add(item("a"));
        return menu;
    }

    @Test
    void itemsShareAGroupUntilAGroupIsAdded() {
        OverflowMenuBuilder menu = menu();
        menu.add(item("b"));
        MenuGroupBuilder group = new MenuGroupBuilder();
        group.add(item("c"));
        menu.add(group);
        menu.add(item("d"));

        assertThat(menu.build().getGroups()).extracting(g -> g.getComponents().size()).containsExactly(2, 1, 1);
    }

    @Test
    void theItemLimitCountsEveryGroup() {
        OverflowMenuBuilder menu = new OverflowMenuBuilder();
        for (int i = 0; i < 7; i++)
            menu.add(item("i" + i));
        MenuGroupBuilder group = new MenuGroupBuilder();
        group.add(item("a"));
        group.add(item("b"));

        assertThatThrownBy(() -> menu.add(group)).hasMessageContaining("at most 8 items");
    }

    @Test
    void anOverflowMenuJoinsTheButtonRowAndNeedsComponentsV2() {
        var buttonsOnly = MessageComponents.group(new ComponentBuilder<?>[]{button("x")});
        var mixed = MessageComponents.group(new ComponentBuilder<?>[]{button("x"), menu()});

        assertThat(MessageComponents.needsV2(buttonsOnly)).isFalse();
        assertThat(mixed).hasSize(1);
        assertThat(((ActionRow) mixed.getFirst()).getComponents()).hasSize(2);
        assertThat(MessageComponents.needsV2(mixed)).isTrue();
    }

    @Test
    void aCollapsibleItemWrapsAButtonInARow() {
        CollapsibleItemBuilder item = new CollapsibleItemBuilder("More");
        item.add(DirectAdds.component("hello", "a collapsible item"));
        item.add(button("x"));
        CollapsibleBuilder collapsible = new CollapsibleBuilder();
        collapsible.add(item);

        assertThat(collapsible.build().getItems().getFirst().getComponents()).hasSize(2);
    }

    @Test
    void aColorPickerKeepsItsDefaultColorInAModal() {
        ColorPickerBuilder picker = new ColorPickerBuilder("c");
        picker.label("Color");
        picker.defaultColor(0xFF0000);
        ModalBuilder modal = new ModalBuilder("m", "M");
        modal.add(picker);

        assertThat(modal.build().toData().toString()).contains("16711680");
    }

    @Test
    void aValueThatDoesNotFitIsRefusedReadably() {
        assertThatThrownBy(() -> new RowBuilder().add(DirectAdds.component("text", "a row")))
            .hasMessageContaining("cannot go in a row");
        assertThatThrownBy(() -> DirectAdds.typed(12, MenuItemBuilder.class, "an overflow menu"))
            .hasMessage("'12' cannot be added to an overflow menu");
    }
}
