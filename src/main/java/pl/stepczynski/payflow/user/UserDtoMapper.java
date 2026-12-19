package pl.stepczynski.payflow.user;

import pl.stepczynski.payflow.account.Account;
import pl.stepczynski.payflow.account.AccountNumberGenerator;
import pl.stepczynski.payflow.user.dto.RegisterUserDto;
import pl.stepczynski.payflow.user.dto.UserDto;
import pl.stepczynski.payflow.user.dto.UserProfileDto;

public class UserDtoMapper {
    static User toEntity(RegisterUserDto registerUserDto) {
        User user = new User();
        user.setFirstName(registerUserDto.getFirstName());
        user.setLastName(registerUserDto.getLastName());
        user.setPesel(registerUserDto.getPesel());
        user.setEmail(registerUserDto.getEmail());
        user.setPassword(registerUserDto.getPassword());
        user.setPhoneNumber(registerUserDto.getPhoneNumber());
        return user;
    }

    public static UserDto toDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setPesel(user.getPesel());
        userDto.setEmail(user.getEmail());
        userDto.setPhoneNumber(user.getPhoneNumber());
        userDto.setCreatedAt(user.getCreatedAt());
        userDto.setUserRole(user.getUserRole());
        userDto.setUserStatus(user.getUserStatus());
        return userDto;
    }

    static UserProfileDto toUserProfileDto(User user, Account account) {
        UserProfileDto dto = new UserProfileDto();
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setAccountNumber(AccountNumberGenerator.format(account.getAccountNumber()));
        dto.setCashBalance(account.getCashBalance());
        dto.setCurrency(account.getCurrency());
        return dto;
    }
}
