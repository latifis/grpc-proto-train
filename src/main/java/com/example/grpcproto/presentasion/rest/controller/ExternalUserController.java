package com.example.grpcproto.presentasion.rest.controller;

import com.example.grpcproto.presentasion.rest.dto.user.ExternalUserResponse;
import com.example.grpcproto.usecase.ExternalUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/external-users")
@Tags(
        value = {
                @Tag(name = "ExternalUserController", description = "Controller for managing external users")
        }
)
public class ExternalUserController {

    private final ExternalUserService externalUserService;

    public ExternalUserController(ExternalUserService externalUserService) {
        this.externalUserService = externalUserService;
    }

    @GetMapping
    @Operation(
            summary = "Get all external users",
            description = "Retrieve a list of all external users."
    )
    public ResponseEntity<List<ExternalUserResponse>> getExternalUsers() {
        List<ExternalUserResponse> users = externalUserService.getAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }
}