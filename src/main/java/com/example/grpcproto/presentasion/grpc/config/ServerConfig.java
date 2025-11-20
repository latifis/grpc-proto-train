package com.example.grpcproto.presentasion.grpc.config;

import com.example.grpcproto.presentasion.grpc.validator.ValidationService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import com.example.grpcproto.presentasion.grpc.handler.UserHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class ServerConfig {
    @Autowired
    private UserHandler userHandler;

    @Autowired
    private ValidationService validationService;

    @Bean
    public Server grpcServer() throws IOException {
        return ServerBuilder.forPort(9091)
                .addService(userHandler)
                .addService(validationService)
                .build()
                .start();
    }
}
