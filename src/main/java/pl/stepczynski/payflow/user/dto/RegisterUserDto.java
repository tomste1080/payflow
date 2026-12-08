package pl.stepczynski.payflow.user.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterUserDto {
    private String firstName;
    private String lastName;
    private String PESEL;
    private String email;
    private String password;
    private String secPassword;
    private String phoneNumber;
}
