package com.example.grpcproto.usecase;

import com.example.grpcproto.domain.User;
import com.example.grpcproto.helper.JwtHelper;
import com.example.grpcproto.presentasion.rest.dto.user.CreateUserRequest;
import com.example.grpcproto.presentasion.rest.dto.user.CreateUserResponse;
import com.example.grpcproto.presentasion.rest.dto.user.LoginRequest;
import com.example.grpcproto.presentasion.rest.dto.user.LoginResponse;
import com.example.grpcproto.repository.pgsql.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private JwtHelper jwtHelper;

    public boolean isUserExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public CreateUserResponse createUser(CreateUserRequest createUserRequest) {
        if (createUserRequest == null) {
            throw new IllegalArgumentException("Request must not be null");
        }
        if (createUserRequest.getEmail() == null || createUserRequest.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (isUserExists(createUserRequest.getEmail())) {
            throw new IllegalStateException("User with email already exists");
        }

        String password = createUserRequest.getPassword();
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String encodedPassword = passwordEncoder.encode(password);
        UUID userId = UUID.randomUUID();

        List<String> phones = createUserRequest.getPhone();

        User user = User.builder()
                .userId(userId)
                .name(createUserRequest.getName())
                .email(createUserRequest.getEmail())
                .password(encodedPassword)
                .phone(phones != null ? phones : new ArrayList<>())
                .build();

        User saved = userRepository.save(user);
        String authToken = jwtHelper.generateToken(saved);

        System.out.println("phones = " + phones);

        return new CreateUserResponse(
                saved.getUserId(),
                saved.getName(),
                saved.getEmail(),
                authToken,
                saved.getPhone()
        );
    }

    public LoginResponse login(LoginRequest loginRequest) {
        if (loginRequest == null) {
            throw new IllegalArgumentException("Request must not be null");
        }
        var userOpt = userRepository.findByEmail(loginRequest.getEmail());
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        User user = userOpt.get();
        boolean isMatch = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
        if (!isMatch) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String authToken = jwtHelper.generateToken(user);
        return new LoginResponse(user.getUserId(), user.getName(), user.getEmail(), authToken);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
