package com.example.grpcproto.presentasion.rest.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class CreateUserRequest {
    @JsonProperty("name")
    @Getter
    @Setter
    private String name;

    @JsonProperty("email")
    @Getter
    @Setter
    private String email;

    @JsonProperty("password")
    @Getter
    @Setter
    private String password;

    @JsonProperty("phone")
    @Getter @Setter
    private List<String> phone;

    public CreateUserRequest(String name, String email, String password, List<String> phone) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }
}
