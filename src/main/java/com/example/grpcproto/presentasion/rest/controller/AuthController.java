package com.example.grpcproto.presentasion.rest.controller;

import com.example.grpcproto.presentasion.rest.dto.user.CreateUserRequest;
import com.example.grpcproto.presentasion.rest.dto.user.CreateUserResponse;
import com.example.grpcproto.presentasion.rest.dto.user.LoginRequest;
import com.example.grpcproto.presentasion.rest.dto.user.LoginResponse;
import com.example.grpcproto.usecase.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tags(
        value = {
                @Tag(name = "AuthController", description = "Controller for user authentication and registration")
        }
)
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/auth/register")
    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account with the provided details."
    )
    public ResponseEntity<CreateUserResponse> register(
            @RequestBody
            @Parameter(
                    description = "Details of the user to be created",
                    required = true
            )
            CreateUserRequest request
    )
    {
        CreateUserResponse response = authService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/auth/login")
    @Operation(
            summary = "User login",
            description = "Authenticate user using email/username and password."
    )
    public ResponseEntity<LoginResponse> login(
            @RequestBody
            @Parameter(description = "Login credentials", required = true)
            LoginRequest request
    ) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(IllegalStateException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", "Conflict");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
