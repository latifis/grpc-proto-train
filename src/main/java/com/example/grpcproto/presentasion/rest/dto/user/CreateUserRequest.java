package com.example.grpcproto.presentasion.rest.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class CreateUserRequest {
    @JsonProperty("name")
    @Getter
    @Setter
    @Schema(
            description = "Full name of the user",
            example = "Latif Cakep"
    )
    private String name;

    @JsonProperty("email")
    @Getter
    @Setter
    @Schema(
            description = "Email address of the user",
            example = "latifcakep@mail.com"
    )
    private String email;

    @JsonProperty("password")
    @Getter
    @Setter
    @Schema(
            description = "Password for the user account",
            example = "strongpassword123"
    )
    private String password;

    @JsonProperty("phone")
    @Getter @Setter
    @Schema(
            description = "List of phone numbers associated with the user",
            example = "[\"+6282222736\", \"+62822227161\"]"
    )
    private List<String> phone;

    public CreateUserRequest(String name, String email, String password, List<String> phone) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }
}
