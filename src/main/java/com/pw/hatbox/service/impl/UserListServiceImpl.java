package com.pw.hatbox.service.impl;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.repository.AddressRepository;
import com.pw.hatbox.repository.UserRepository;
import com.pw.hatbox.service.DataService;
import com.pw.hatbox.service.UserListService;
import com.pw.hatbox.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserListServiceImpl implements UserListService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final DataService dataService;

    @Override
    @Transactional
    public Flux<Void> create(List<CreateUserRequest> createUserRequests) {
        return Flux.fromIterable(createUserRequests)
                .flatMap(createUserRequest -> dataService.create(createUserRequest)
                .doOnError(err -> log.error("Error saving user {}", createUserRequest, err))
                .then());
    }
}
