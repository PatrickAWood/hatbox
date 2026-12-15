package com.pw.hatbox.service;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import reactor.core.publisher.Mono;

public interface DataService {

    Mono<Void> create(CreateUserRequest createUserRequest);
}
