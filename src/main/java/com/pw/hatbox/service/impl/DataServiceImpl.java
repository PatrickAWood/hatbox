package com.pw.hatbox.service.impl;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.service.DataService;
import com.pw.hatbox.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataServiceImpl implements DataService {

    private final UserService userService;

    @Override
    public Mono<Void> create(CreateUserRequest createUserRequest) {
        return userService.create(createUserRequest)
                .retryWhen(Retry.backoff(1, Duration.ofMillis(1000))
                .doBeforeRetry(signal -> log.warn("Create user retry number {}", signal.totalRetries() + 1)));
    }
}
