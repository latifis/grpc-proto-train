package com.example.grpcproto.presentasion.rest.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

public class UpdateUserResponse {
    @JsonProperty("user_id")
    @Getter
    @Setter
    private String userId;

    @JsonProperty("name")
    @Getter
    @Setter
    private String name;

    @JsonProperty("email")
    @Getter
    @Setter
    private String email;

    public UpdateUserResponse(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }
}

