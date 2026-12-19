package pl.stepczynski.payflow.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.account.AccountService;
import pl.stepczynski.payflow.account.AccountStatus;
import pl.stepczynski.payflow.exception.EmailAlreadyExistException;
import pl.stepczynski.payflow.exception.NotMatchPasswordException;
import pl.stepczynski.payflow.exception.PhoneNumberAlreadyExistException;
import pl.stepczynski.payflow.user.dto.RegisterUserDto;
import pl.stepczynski.payflow.user.dto.UserProfileDto;
import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AccountService accountService;
    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldThrowWhenPasswordsDoNotMatch() {
        RegisterUserDto registerUserDto = createRegisterUserDto("Jan", "Kowalski", "12345678900", "jan@gmail.com", "jankowalski123", "jankowalski12", "123456789");

        assertThrows(NotMatchPasswordException.class, () -> userService.registerUser(registerUserDto));
        verify(userRepository, never()).save(any());
        verify(accountService, never()).createAccount(any());
    }

    @Test
    void shouldThrowWhenEmailExists() {
        RegisterUserDto registerUserDto = createRegisterUserDto("Jan", "Kowalski", "12345678900", "jan@gmail.com", "jankowalski123", "jankowalski123", "123456789");

        when(userRepository.existsByEmail("jan@gmail.com"))
                .thenReturn(true);

        assertThrows(EmailAlreadyExistException.class, () -> userService.registerUser(registerUserDto));
        verify(userRepository, never()).save(any());
        verify(accountService, never()).createAccount(any());
    }

    @Test
    void shouldThrowWhenPhoneNumberExists() {
        RegisterUserDto registerUserDto = createRegisterUserDto("Jan", "Kowalski", "12345678900", "jan@gmail.com", "jankowalski123", "jankowalski123", "123456789");

        when(userRepository.existsByPhoneNumber("123456789"))
                .thenReturn(true);

        assertThrows(PhoneNumberAlreadyExistException.class, () -> userService.registerUser(registerUserDto));
        verify(userRepository, never()).save(any());
        verify(accountService, never()).createAccount(any());
    }

    @Test
    void shouldRegisterUser() {
        RegisterUserDto registerUserDto = createRegisterUserDto("Jan", "Kowalski", "12345678900", "jan@gmail.com", "jankowalski123", "jankowalski123", "123456789");

        when(userRepository.existsByEmail("jan@gmail.com"))
                .thenReturn(false);
        when(userRepository.existsByPhoneNumber("123456789"))
                .thenReturn(false);
        when(passwordEncoder.encode(registerUserDto.getPassword()))
                .thenReturn("hash");

        userService.registerUser(registerUserDto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();
        verify(accountService).createAccount(savedUser);

        assertThat(savedUser.getUserStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(savedUser.getUserRole()).isEqualTo(UserRole.USER);
        assertThat(savedUser.getEmail()).isEqualTo(registerUserDto.getEmail());
        assertThat(savedUser.getPassword()).isEqualTo("hash");
    }

    @Test
    void shouldReturnUserProfile() {
        User user = new User();
        user.setId(1L);
        user.setPhoneNumber("123456789");
        user.setEmail("example@example.com");
        user.setFirstName("Jan");
        user.setLastName("Kowalski");
        user.setUserRole(UserRole.USER);
        user.setUserStatus(UserStatus.ACTIVE);

        Account account = new Account();
        account.setId(10L);
        account.setAccountNumber("61889937668460658398821749");
        account.setCashBalance(new BigDecimal("100"));
        account.setCurrency("PLN");
        account.setUser(user);
        account.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(accountRepository.findByUser_Id(1L)).thenReturn(Optional.of(account));

        UserProfileDto profile = userService.getProfile(1L);

        assertEquals("example@example.com", profile.getEmail());
        assertEquals("Jan", profile.getFirstName());
        assertEquals(0, new BigDecimal("100").compareTo(account.getCashBalance()));
        assertEquals("61 8899 3766 8460 6583 9882 1749", profile.getAccountNumber());
    }

    private RegisterUserDto createRegisterUserDto(
            String firstName, String lastName, String pesel, String email, String password, String secPassword, String phoneNumber
    ) {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setFirstName(firstName);
        registerUserDto.setLastName(lastName);
        registerUserDto.setPesel(pesel);
        registerUserDto.setEmail(email);
        registerUserDto.setPassword(password);
        registerUserDto.setSecPassword(secPassword);
        registerUserDto.setPhoneNumber(phoneNumber);
        return registerUserDto;
    }
}
