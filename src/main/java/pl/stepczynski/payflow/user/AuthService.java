package pl.stepczynski.payflow.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import pl.stepczynski.payflow.config.security.JwtService;
import pl.stepczynski.payflow.user.dto.LoginRequestDto;
import pl.stepczynski.payflow.user.dto.LoginResponseDto;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private  final JwtService jwtService;

    public LoginResponseDto login(LoginRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow();
        String token = jwtService.generateToken(user);
        return new LoginResponseDto(token);
    }
}
