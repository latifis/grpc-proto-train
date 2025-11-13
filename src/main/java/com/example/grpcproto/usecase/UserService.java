package com.example.grpcproto.usecase;

import com.example.grpcproto.domain.User;
import com.example.grpcproto.presentasion.rest.dto.user.GetMeResponse;
import com.example.grpcproto.presentasion.rest.dto.user.UpdateUserRequest;
import com.example.grpcproto.presentasion.rest.dto.user.UpdateUserResponse;
import com.example.grpcproto.repository.pgsql.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public GetMeResponse getMe(UUID id) {
        User user = userRepository.findByUserId(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new GetMeResponse(user.getUserId().toString(), user.getName(), user.getEmail());

    }

    public UpdateUserResponse updateUser(UpdateUserRequest updateUserRequest) {
        if (updateUserRequest == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        UUID userUuid;
        try {
            userUuid = UUID.fromString(updateUserRequest.getUserId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid userId format", e);
        }

        User user = userRepository.findById(userUuid.toString())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (updateUserRequest.getName() != null) {
            user.setName(updateUserRequest.getName());
        }
        if (updateUserRequest.getEmail() != null) {
            user.setEmail(updateUserRequest.getEmail());
        }

        if (updateUserRequest.getPhone() != null && !updateUserRequest.getPhone().isEmpty()) {
            user.setPhone(updateUserRequest.getPhone());
        }

        User updated = userRepository.save(user);

        return new UpdateUserResponse(
                updated.getUserId().toString(),
                updated.getName(),
                updated.getEmail(),
                updated.getPhone()
        );
    }
}
