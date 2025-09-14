package com.meratodo.user_service.service;

import com.meratodo.user_service.enums.Role;
import com.meratodo.user_service.grpc.*;
import com.meratodo.user_service.model.User;
import com.meratodo.user_service.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;


@GrpcService
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void findById(FindByIdRequest request, StreamObserver<UserResponse> responseObserver) {
        userRepository.findById(request.getId()).ifPresent(user -> {
            responseObserver.onNext(toProto(user));
            responseObserver.onCompleted();
        });
    }

    @Override
    public void findByEmail(FindByEmailRequest request, StreamObserver<UserResponse> responseObserver) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new RuntimeException(request.getEmail() + " user not found");
        }
        responseObserver.onNext(toProto(user));
        responseObserver.onCompleted();
    }

    @Override
    public void saveUser(SaveUserRequest request, StreamObserver<UserResponse> responseObserver) {
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setAvatarUrl(request.getAvatarUrl());
        user.setRole(Role.valueOf(request.getRole()));
        user.setEmailVarified(request.getEmailVerified());
        user.setTwoStepVerificationEnabled(request.getTwoStepVerificationEnabled());
        user.setFailedLoginAttempts(request.getFailedLoginAttempts());
        user.setLockedUntil(request.getLockedUntil());
        User savedUser = userRepository.save(user);

        UserResponse response = UserResponse.newBuilder()
                .setId(savedUser.getId())
                .setName(savedUser.getName())
                .setEmail(savedUser.getEmail())
                .setPassword(savedUser.getPassword())
                .setAvatarUrl(savedUser.getAvatarUrl())
                .setRole(savedUser.getRole().toString())
                .setEmailVerified(savedUser.isEmailVarified())
                .setTwoStepVerificationEnabled(savedUser.isTwoStepVerificationEnabled())
                .setFailedLoginAttempts(savedUser.getFailedLoginAttempts())
                .setLockedUntil(savedUser.getLockedUntil())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private UserResponse toProto(User entity) {
        return UserResponse.newBuilder()
                .setId(entity.getId())
                .setName(entity.getName())
                .setEmail(entity.getEmail())
                .setPassword(entity.getPassword())
                .setAvatarUrl(entity.getAvatarUrl() != null ? entity.getAvatarUrl() : "")
                .setRole(entity.getRole().toString())
                .setEmailVerified(entity.isEmailVarified())
                .setTwoStepVerificationEnabled(entity.isTwoStepVerificationEnabled())
                .setFailedLoginAttempts(entity.getFailedLoginAttempts())
                .setLockedUntil(entity.getLockedUntil() != null ? entity.getLockedUntil() : 0)
                .build();
    }

}
