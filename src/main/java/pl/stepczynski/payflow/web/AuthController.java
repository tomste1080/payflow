package pl.stepczynski.payflow.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.stepczynski.payflow.user.AuthService;
import pl.stepczynski.payflow.user.UserService;
import pl.stepczynski.payflow.user.dto.LoginRequestDto;
import pl.stepczynski.payflow.user.dto.LoginResponseDto;
import pl.stepczynski.payflow.user.dto.RegisterUserDto;
import pl.stepczynski.payflow.user.dto.UserDto;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    ResponseEntity<UserDto> registerUser(@Valid @RequestBody RegisterUserDto registerUserDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerUser(registerUserDto));
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponseDto> loginUser(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }
}
