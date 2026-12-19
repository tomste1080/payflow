package pl.stepczynski.payflow.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountService;
import pl.stepczynski.payflow.exception.*;
import pl.stepczynski.payflow.user.dto.RegisterUserDto;
import pl.stepczynski.payflow.user.dto.UserDto;
import pl.stepczynski.payflow.user.dto.UserProfileDto;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountService accountService;
    private final AccountRepository accountRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AccountService accountService,
                       AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public UserDto registerUser(RegisterUserDto registerUserDto) {
        checkRegisterUserDto(registerUserDto);
        User user = createUser(registerUserDto);
        userRepository.save(user);
        accountService.createAccount(user);
        return UserDtoMapper.toDto(user);
    }

    private void checkRegisterUserDto(RegisterUserDto registerUserDto) {
        if (!registerUserDto.getPassword().equals(registerUserDto.getSecPassword())) {
            throw new NotMatchPasswordException("Passwords don't match");
        }
        if (userRepository.existsByEmail(registerUserDto.getEmail())) {
            throw new EmailAlreadyExistException("User with email: " + registerUserDto.getEmail() + " exists");
        }
        if (userRepository.existsByPhoneNumber(registerUserDto.getPhoneNumber())) {
            throw new PhoneNumberAlreadyExistException("User with phone number: " + registerUserDto.getPhoneNumber() + " exists");
        }
    }

    private User createUser(RegisterUserDto registerUserDto) {
        User user = UserDtoMapper.toEntity(registerUserDto);
        user.setPassword(passwordEncoder.encode(registerUserDto.getPassword()));
        user.setUserRole(UserRole.USER);
        user.setUserStatus(UserStatus.ACTIVE);
        return user;
    }

    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Account account = accountRepository.findByUser_Id(userId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        return UserDtoMapper.toUserProfileDto(user, account);
    }
}
