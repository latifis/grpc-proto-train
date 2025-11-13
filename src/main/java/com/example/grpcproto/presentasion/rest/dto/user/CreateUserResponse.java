package com.example.grpcproto.presentasion.rest.dto.user;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

public class CreateUserResponse {
    @Getter
    @Setter
    private UUID userId;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private String email;
    @Getter
    @Setter
    private String authToken;
    @Getter
    @Setter
    private List<String> phone;

    public CreateUserResponse(UUID userId, String name, String email, String authToken, List<String> phone) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.authToken = authToken;
        this.phone = phone;
    }

}
