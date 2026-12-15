package com.pw.hatbox.service;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserService {

    Flux<User> get();

    Mono<User> create(User user);

    Mono<Void> create(CreateUserRequest createUserRequest);

    Flux<String> getWithAddress();

    void sendMessage(User user);

    Mono<Address> create(Address address);
}
