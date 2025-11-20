package com.example.grpcproto.presentasion.grpc.validator;

import com.example.grpcproto.proto.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.ArrayList;
import java.util.List;

@GrpcService
public class ValidationService extends ValidationServiceGrpc.ValidationServiceImplBase {

    @Override
    public void validateProfile(ValidationRequest request, StreamObserver<ValidationResponse> responseObserver) {
        UserProfile profile = request.getProfile();
        List<String> errors = new ArrayList<>();

        if (profile.getUsername().length() < 5 || profile.getUsername().length() > 20)
            errors.add("Username must be between 5 and 20 characters");

        if (!profile.getEmail().contains("@"))
            errors.add("Invalid email format");

        if (profile.getAge() < 18)
            errors.add("Age must be 18 or older");

        if (!profile.hasShippingAddress())
            errors.add("Shipping address is required");
        else if (!profile.getShippingAddress().getZipCode().matches("\\d{5}"))
            errors.add("Zip code must be 5 digits");

        boolean hasMobile = profile.getPhonesList().stream()
                .anyMatch(phone -> phone.getType() == PhoneType.MOBILE);
        if (!hasMobile)
            errors.add("At least one MOBILE phone is required");

        ValidationResponse response = ValidationResponse.newBuilder()
                .setIsValid(errors.isEmpty())
                .addAllErrors(errors)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
