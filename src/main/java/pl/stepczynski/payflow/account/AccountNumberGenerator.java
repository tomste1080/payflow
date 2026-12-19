package pl.stepczynski.payflow.account;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {
    SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 26; i++) {
            int randomNumber = secureRandom.nextInt(10);
            sb.append(randomNumber);
        }
        return sb.toString();
    }

    public static String format(String accountNumber) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < accountNumber.length(); i++) {
            if (i >= 2 && (i-2) % 4 == 0) {
                sb.append(" ");
            }
            sb.append(accountNumber.charAt(i));
        }
        return sb.toString();
    }
}
