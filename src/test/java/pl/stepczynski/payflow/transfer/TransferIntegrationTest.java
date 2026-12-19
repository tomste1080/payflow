package pl.stepczynski.payflow.transfer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.stepczynski.payflow.IntegrationTestBase;
import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountRepository;
import pl.stepczynski.payflow.user.UserService;
import pl.stepczynski.payflow.user.dto.RegisterUserDto;
import pl.stepczynski.payflow.user.dto.UserDto;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransferIntegrationTest extends IntegrationTestBase {
    @Autowired
    private UserService userService;
    @Autowired
    private TransferService transferService;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldTransferMoneyBetweenUsers() {
        UserDto sender = createUser();
        UserDto recipient = createUser();

        transferService.topUp(sender.getId(), new BigDecimal("100"), "key-1", "doładowanie");
        transferService.transfer(sender.getId(), recipient.getPhoneNumber(), new BigDecimal("30"), "key-2", "przelew");

        Long senderAccountId = accountRepository.findAccountIdByUserId(sender.getId()).orElseThrow();
        Account senderAccount = accountRepository.findById(senderAccountId).orElseThrow();
        assertEquals(0 ,new BigDecimal("70").compareTo(senderAccount.getCashBalance()));

        Long recipientAccountId = accountRepository.findAccountIdByUserId(recipient.getId()).orElseThrow();
        Account recipientAccount = accountRepository.findById(recipientAccountId).orElseThrow();
        assertEquals(0, new BigDecimal("30").compareTo(recipientAccount.getCashBalance()));

        BigDecimal sum = jdbcTemplate.queryForObject("SELECT SUM(amount) FROM ledger_entry", BigDecimal.class);
        assertEquals(0, BigDecimal.ZERO.compareTo(sum));
    }

    private UserDto createUser() {
        RegisterUserDto registerUserDto = new RegisterUserDto();
        registerUserDto.setFirstName("Jan");
        registerUserDto.setLastName("Kowalski");
        registerUserDto.setPesel("12345678900");
        registerUserDto.setEmail(UUID.randomUUID() + "@example.com");
        registerUserDto.setPassword("jankowalski123");
        registerUserDto.setSecPassword("jankowalski123");
        registerUserDto.setPhoneNumber(String.valueOf(ThreadLocalRandom.current().nextLong(100_000_000L, 1_000_000_000L)));
        return userService.registerUser(registerUserDto);
    }
}
