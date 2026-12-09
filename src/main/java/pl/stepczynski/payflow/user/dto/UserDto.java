package pl.stepczynski.payflow.user.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.stepczynski.payflow.user.UserRole;
import pl.stepczynski.payflow.user.UserStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String pesel;
    private String email;
    private String phoneNumber;
    private LocalDateTime createdAt;
    private UserRole userRole;
    private UserStatus userStatus;
}
