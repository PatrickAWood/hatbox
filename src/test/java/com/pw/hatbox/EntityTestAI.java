package com.pw.hatbox;

import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class EntityTestAI {

    @Autowired
    private WebTestClient webTestClient;

    @ParameterizedTest
    @MethodSource("entities")
    <T> void createsEntity(
            String uri,
            T request,
            Class<T> responseType,
            String expectedValue,
            Function<T, String> extractor) {

        T response = webTestClient.post()
                .uri(uri)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(responseType)
                .returnResult()
                .getResponseBody();

        assertEquals(expectedValue, extractor.apply(response));
    }

    static Stream<Arguments> entities() {
        return Stream.of(
                arguments(
                        "/user",
                        User.builder()
                                .firstName("A")
                                .surname("Person")
                                .build(),
                        User.class,
                        "A Person",
                        (Function<User, String>)
                                user -> user.getFirstName() + " " + user.getSurname()
                ),
                arguments(
                        "/user/address",
                        Address.builder()
                                .personId(1L)
                                .street("Some Street")
                                .build(),
                        Address.class,
                        "Some Street",
                        (Function<Address, String>) Address::getStreet
                )
        );
    }
}