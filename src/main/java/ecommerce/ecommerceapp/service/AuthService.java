package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.User;
import ecommerce.ecommerceapp.repository.UserRepository;
import ecommerce.ecommerceapp.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void register(String username, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already taken");
        }
        userRepository.save(new User(username, passwordEncoder.encode(rawPassword), "ROLE_USER"));
    }

    public String login(String username, String rawPassword) {
        // Throws BadCredentialsException on failure -> handled by global exception handler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, rawPassword));
        return jwtService.generateToken(username);
    }
}
