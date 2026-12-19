package pl.stepczynski.payflow.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.stepczynski.payflow.exception.CannotBlockAdminException;
import pl.stepczynski.payflow.exception.UserNotFoundException;
import pl.stepczynski.payflow.user.User;
import pl.stepczynski.payflow.user.UserRepository;
import pl.stepczynski.payflow.user.UserRole;
import pl.stepczynski.payflow.user.UserStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void shouldBlockUser() {
        User user = createUser(UserRole.USER, UserStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        adminService.blockUser(user.getId());

        assertEquals(UserStatus.BLOCKED, user.getUserStatus());
    }

    @Test
    void shouldNotBlockAdmin() {
        User user = createUser(UserRole.ADMIN, UserStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(CannotBlockAdminException.class, () -> adminService.blockUser(user.getId()));
        assertEquals(UserStatus.ACTIVE, user.getUserStatus());
    }

    @Test
    void shouldThrowWhenUserToBlockNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> adminService.blockUser(1L));
    }

    @Test
    void shouldUnblockUser() {
        User user = createUser(UserRole.USER, UserStatus.BLOCKED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        adminService.unblockUser(user.getId());

        assertEquals(UserStatus.ACTIVE, user.getUserStatus());
    }

    private User createUser(UserRole role, UserStatus status) {
        User user = new User();
        user.setId(1L);
        user.setUserRole(role);
        user.setUserStatus(status);
        return user;
    }
}
