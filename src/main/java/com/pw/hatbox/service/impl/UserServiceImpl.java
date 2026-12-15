package com.pw.hatbox.service.impl;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.repository.AddressRepository;
import com.pw.hatbox.repository.UserRepository;
import com.pw.hatbox.service.MessageService;
import com.pw.hatbox.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final MessageService messageService;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public Flux<User> get() {
        return userRepository.findAll().delayElements(Duration.ofMillis(1000));
    }

    @Override
    public Mono<User> create(User user) {
        return userRepository.save(user)
//                .doOnNext(this::sendMessage)
                .flatMap(savedUser -> addressRepository.save(new Address(savedUser.getId(), "Default address")).then(Mono.just(savedUser)))
                .doOnError(err -> log.error("Error saving user {}", user, err))
                .doOnSuccess(savedUser -> log.info("Saved user {}", savedUser));
    }

    @Override
    @Transactional(propagation = Propagation.NESTED)
    public Mono<Void> create(CreateUserRequest createUserRequest) {
        return userRepository.save(new User(createUserRequest.getFirstName(), createUserRequest.getSurname()))
                .doOnNext(savedUser -> log.info("Saved user {}", savedUser))
                .doOnNext(messageService::sendMessage)
                .flatMap(savedUser -> addressRepository.save(Address.builder().personId(savedUser.getId()).street(createUserRequest.getStreet()).build()))
                .doOnError(err -> log.error("Error saving user {}", createUserRequest, err))
                .doOnSuccess(savedAddress -> log.info("Saved address {}", savedAddress))
                .then();
    }

    @Override
    public Flux<String> getWithAddress() {
        return userRepository.findUsersWithAddress().delayElements(Duration.ofMillis(1000))
                .map(userWithAddress -> userWithAddress.getFirstName() + " " + userWithAddress.getSurname() + ", " + userWithAddress.getStreet());
    }

    @Override
    public void sendMessage(User user) {
        System.out.println("Sending message");
//        kafkaTemplate.send(
//                "pw-topic-1",
//                String.format("Created user %s %s with ID %s", user.getFirstName(), user.getSurname(), user.getId())
//        ).whenComplete((result, err) -> {
//            if (err == null) {
//                log.info("Sent message {} with offset {}", result.getProducerRecord(), result.getRecordMetadata().offset());
//            } else {
//                log.error("Error sending message", err);
//            }
//        });
    }

    @Override
    public Mono<Address> create(Address address) {
        return addressRepository.save(address);
    }
}
