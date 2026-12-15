package com.pw.hatbox;

import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class EntityTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testCreateUser() {
        User user = User.builder().firstName("A").surname("Person").build();
        User createdUser = webTestClient
                .post().uri("/user")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(user))
                .exchange()
                .expectStatus()
                .isCreated()
                .expectBody(User.class)
                .returnResult()
                .getResponseBody();
        assertNotNull(createdUser);
        assertEquals("A Person", String.format("%s %s", createdUser.getFirstName(), createdUser.getSurname()));
    }

    @Test
    void testCreateAddress() {
        Address address = Address.builder().personId(1L).street("Some Street").build();
        Address createdAddress = webTestClient
                .post().uri("/user/address")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(address))
                .exchange()
                .expectStatus()
                .isCreated()
                .expectBody(Address.class)
                .returnResult()
                .getResponseBody();
        assertNotNull(createdAddress);
        assertEquals("Some Street", createdAddress.getStreet());
    }

}
