package com.pw.hatbox.service;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface UserListService {

    Flux<Void> create(List<CreateUserRequest> createUserRequests);
}
