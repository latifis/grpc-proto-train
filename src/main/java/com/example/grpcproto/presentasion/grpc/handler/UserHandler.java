package com.example.grpcproto.presentasion.grpc.handler;

import com.example.grpcproto.presentasion.rest.dto.user.UpdateUserResponse;
import com.example.grpcproto.presentasion.rest.dto.user.UpdateUserRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import com.example.grpcproto.presentasion.rest.dto.user.*;
import com.example.grpcproto.proto.*;
import com.example.grpcproto.usecase.AuthService;
import com.example.grpcproto.usecase.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserHandler extends UserServiceGrpc.UserServiceImplBase {
    @Autowired
    AuthService authService;

    @Autowired
    UserService userService;

    @Override
    public void getUserDetail(GetUserDetailRequest request, StreamObserver<GetUserDetailResponse> responseObserver) {
        String userId = request.getUserId();
        GetMeResponse response = userService.getMe(UUID.fromString(userId));
        GetUserDetailResponse.Builder builder = GetUserDetailResponse.newBuilder();
        builder.setUserId(response.getUserId());
        builder.setName(response.getName());
        builder.setEmail(response.getEmail());
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }
    @Override
    public void createNewUser(CreateNewUserRequest request, StreamObserver<CreateNewUserResponse> responseObserver) {
        ManagedChannel channel = null;
        try {
            String name = request.getName();
            String email = request.getEmail();
            String password = request.getPassword();
            List<String> phoneList = request.getPhoneList();

            ValidationRequest validationRequest = ValidationRequest.newBuilder()
                    .setRequestId(UUID.randomUUID().toString())
                    .setProfile(UserProfile.newBuilder()
                            .setUsername(name)
                            .setEmail(email)
                            .setAge(20)
                            .addAllPhones(
                                    phoneList.stream()
                                            .map(phone -> Phone.newBuilder()
                                                    .setType(PhoneType.MOBILE)
                                                    .setNumber(phone)
                                                    .build())
                                            .toList()
                            )
                            .build())
                    .build();

            channel = ManagedChannelBuilder
                    .forAddress("localhost", 9091)
                    .usePlaintext()
                    .build();

            ValidationServiceGrpc.ValidationServiceBlockingStub validationStub =
                    ValidationServiceGrpc.newBlockingStub(channel);

            ValidationResponse validationResponse = validationStub.validateProfile(validationRequest);

            if (!validationResponse.getIsValid()) {
                String errors = String.join(", ", validationResponse.getErrorsList());
                throw new IllegalArgumentException("Validation failed: " + errors);
            }

            CreateUserResponse newUser = authService.createUser(
                    new CreateUserRequest(name, email, password, phoneList)
            );

            CreateNewUserResponse response = CreateNewUserResponse.newBuilder()
                    .setUserId(newUser.getUserId().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            if (channel != null && !channel.isShutdown()) {
                channel.shutdown();
            }
        }
    }

    @Override
    public void updateUser(UpdateExistUserRequest request, StreamObserver<UpdateExistUserResponse> responseObserver) {
        try {
            String userId = request.getUserId();
            String name = request.getName();
            String email = request.getEmail();
            List<String> phone = request.getPhoneList();

            UpdateUserResponse user = userService.updateUser(
                    new UpdateUserRequest(userId, name, email, phone)
            );

            UpdateExistUserResponse response = UpdateExistUserResponse.newBuilder()
                    .setUserId(user.getUserId())
                    .setName(user.getName())
                    .setEmail(user.getEmail())
                    .addAllPhone(user.getPhone())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
