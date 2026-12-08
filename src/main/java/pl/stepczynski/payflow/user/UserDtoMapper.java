package pl.stepczynski.payflow.user;

import pl.stepczynski.payflow.user.dto.RegisterUserDto;

import java.time.LocalDateTime;

public class UserDtoMapper {
    static User toEntity(RegisterUserDto registerUserDto) {
        User user = new User();
        user.setFirstName(registerUserDto.getFirstName());
        user.setLastName(registerUserDto.getLastName());
        user.setPESEL(registerUserDto.getPESEL());
        user.setEmail(registerUserDto.getEmail());
        user.setPassword(registerUserDto.getPassword());
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }
}
