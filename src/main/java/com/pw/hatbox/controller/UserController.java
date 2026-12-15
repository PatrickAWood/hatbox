package com.pw.hatbox.controller;


import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.service.DataService;
import com.pw.hatbox.service.UserListService;
import com.pw.hatbox.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@ResponseBody
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final DataService dataService;
    private final UserListService userListService;

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<User> get() {
        return userService.get();
    }

    @GetMapping(path = "/getWithAddress", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> getWithAddress() {
        return userService.getWithAddress();
    }

    @GetMapping("/list")
    public Mono<List<User>> getList() {
        return userService.get().collectList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<User> create(@RequestBody User user) {
        return userService.create(user);
    }

    @PostMapping("/address")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Address> create(@RequestBody Address address) {
        return userService.create(address);
    }

    @PostMapping("/createWithAddress")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ResponseEntity<Void>> create(@RequestBody CreateUserRequest createUserRequest) {
        return dataService.create(createUserRequest)
                .then(Mono.just(new ResponseEntity<>(HttpStatus.CREATED)));
    }

    @PostMapping("/createList")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ResponseEntity<Void>> createList(@RequestBody List<CreateUserRequest> createUserRequests) {
        return userListService.create(createUserRequests)
                .then(Mono.just(new ResponseEntity<>(HttpStatus.CREATED)));
    }

    // won't work here!
    @Transactional
    public Flux<Void> create(List<CreateUserRequest> createUserRequests) {
        return Flux.fromIterable(createUserRequests)
                .flatMap(createUserRequest -> dataService.create(createUserRequest)
//                        .doOnError(err -> log.error("Error saving user {}", createUserRequest, err))
                        .then());
    }

}
