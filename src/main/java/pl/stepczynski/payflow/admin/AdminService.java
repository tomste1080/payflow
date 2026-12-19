package pl.stepczynski.payflow.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.exception.CannotBlockAdminException;
import pl.stepczynski.payflow.user.*;
import pl.stepczynski.payflow.user.dto.UserDto;

@Service
public class AdminService {
    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void blockUser(Long userId) {
        User user = findUserById(userId);
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new CannotBlockAdminException("Admin accounts cannot be blocked");
        }
        user.setUserStatus(UserStatus.BLOCKED);
    }

    @Transactional
    public void unblockUser(Long userId) {
        User user = findUserById(userId);
        user.setUserStatus(UserStatus.ACTIVE);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public Page<UserDto> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(UserDtoMapper::toDto);
    }
}
