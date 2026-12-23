package net.itsthesky.disky5.actions;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.SelfMember;
import net.dv8tion.jda.api.requests.restaction.order.RoleOrderAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RolePositionTest {

    private final Guild guild = mock(Guild.class);
    private final SelfMember self = mock(SelfMember.class);
    private final RoleOrderAction action = mock(RoleOrderAction.class);
    private final Role low = mock(Role.class);
    private final Role middle = mock(Role.class);
    private final Role bot = mock(Role.class);

    @BeforeEach
    void setUp() {
        when(guild.getSelfMember()).thenReturn(self);
        when(guild.modifyRolePositions(true)).thenReturn(action);
        when(action.selectPosition(low)).thenReturn(action);
        when(action.getCurrentOrder()).thenReturn(List.of(low, middle, bot));
        when(action.getSelectedPosition()).thenReturn(0);
        when(self.canInteract(low)).thenReturn(true);
        when(self.canInteract(middle)).thenReturn(true);
        when(low.getGuild()).thenReturn(guild);
    }

    @Test
    void limitsThePositionToTheRolesTheBotCanReorder() {
        RoleActions.moveTo(low, 10);

        verify(action).moveTo(1);
    }

    @Test
    void movesAboveAnotherRole() {
        when(middle.getGuild()).thenReturn(guild);

        RoleActions.moveRoleAbove(low, middle);

        verify(action).moveTo(1);
    }

    @Test
    void refusesARoleAboveTheBot() {
        when(bot.getGuild()).thenReturn(guild);
        when(bot.getName()).thenReturn("Admin");

        assertThatThrownBy(() -> RoleActions.moveTo(bot, 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot move the role 'Admin'");
    }

    @Test
    void refusesTheEveryoneRole() {
        when(low.isPublicRole()).thenReturn(true);

        assertThatThrownBy(() -> RoleActions.moveTo(low, 1))
            .hasMessage("the everyone role cannot be moved");
    }
}
