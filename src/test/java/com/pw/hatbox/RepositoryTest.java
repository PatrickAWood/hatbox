package com.pw.hatbox;

import com.pw.hatbox.domain.dto.CreateUserRequest;
import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.repository.AddressRepository;
import com.pw.hatbox.service.MessageService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doThrow;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class RepositoryTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private R2dbcEntityTemplate r2dbcEntityTemplate;

    @MockitoSpyBean
    private AddressRepository mockAddressRepository;

    @MockitoSpyBean
    private MessageService mockMessageService;

    @BeforeEach
    void deleteAll() {
        System.out.println("Deleting all");
        Mockito.reset(mockAddressRepository, mockMessageService);
        r2dbcEntityTemplate.delete(Address.class).all().as(StepVerifier::create).assertNext(count -> assertTrue(count >=0)).verifyComplete();
        r2dbcEntityTemplate.delete(User.class).all().as(StepVerifier::create).assertNext(count -> assertTrue(count >=0)).verifyComplete();
    }

    @Test
    void testRepository() {
        CreateUserRequest createUserRequest = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        webTestClient
                .post().uri("/user/createWithAddress")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(createUserRequest))
                .exchange()
                .expectStatus().isCreated();
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
        String response = webTestClient
                .get().uri("/user/getWithAddress")
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<String>() {})
                .returnResult().getResponseBody();
        System.out.println(response);
    }

    @Test
    void when_AddressFails_Then_UserNotSaved() {
        // mock an exception on the second save, the save of the address
        doThrow(new RuntimeException("Test error")).when(mockAddressRepository).save(any(Address.class));
        CreateUserRequest createUserRequest = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        // make a request
        webTestClient
                .post().uri("/user/createWithAddress")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(createUserRequest))
                .exchange()
                .expectStatus().is5xxServerError();
        // output the contents of the database
        System.out.println("Users:");
        r2dbcEntityTemplate.select(User.class).all().subscribe(System.out::println);
        System.out.println("Addresses:");
        r2dbcEntityTemplate.select(Address.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .verifyComplete();
        r2dbcEntityTemplate.select(User.class).all()
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    void when_AddressFailsThenSucceeds_Then_UserSaved() {
        doThrow(new RuntimeException("Test error"))
                .doCallRealMethod()
                .when(mockMessageService).sendMessage(any(User.class));
        CreateUserRequest createUserRequest = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        webTestClient
                .post().uri("/user/createWithAddress")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(createUserRequest))
                .exchange()
                .expectStatus().isCreated();
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
        r2dbcEntityTemplate.select(User.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
    }

    @Test
    void when_ListSent_Then_UsersSaved() {
        CreateUserRequest createUserRequest1 = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        CreateUserRequest createUserRequest2 = CreateUserRequest.builder().firstName("Brinson").surname("Antwill")
                .street("12 Church Street").build();
        webTestClient
                .post().uri("/user/createList")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(List.of(createUserRequest1, createUserRequest2)))
                .exchange()
                .expectStatus().isCreated();
        r2dbcEntityTemplate.select(User.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .assertNext(address -> Assertions.assertNotNull(address))
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
        r2dbcEntityTemplate.select(User.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
    }

    @Test
    void when_OneElementOfAListFails_Then_NoneSaved() {
        doCallRealMethod()
                .doThrow(new RuntimeException("Test error"))
                .when(mockMessageService).sendMessage(any(User.class));
        CreateUserRequest createUserRequest1 = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        CreateUserRequest createUserRequest2 = CreateUserRequest.builder().firstName("Brinson").surname("Antwill")
                .street("12 Church Street").build();
        webTestClient
                .post().uri("/user/createList")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(List.of(createUserRequest1, createUserRequest2)))
                .exchange()
                .expectStatus().is5xxServerError();
        r2dbcEntityTemplate.select(User.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .verifyComplete();
        r2dbcEntityTemplate.select(User.class).all()
                .as(StepVerifier::create)
                .verifyComplete();
    }

    @Test
    void when_ListSentWithError_Then_UsersSavedOnce() {
        // set up the mock so that the first user fails on the first attempt and then succeeds
        doThrow(new RuntimeException("Test error"))
                .doCallRealMethod()
                .when(mockMessageService).sendMessage(any(User.class));
        CreateUserRequest createUserRequest1 = CreateUserRequest.builder().firstName("Simon").surname("Costelloe")
                .street("The Grange, Parktown").build();
        CreateUserRequest createUserRequest2 = CreateUserRequest.builder().firstName("Brinson").surname("Antwill")
                .street("12 Church Street").build();
        webTestClient
                .post().uri("/user/createList")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(List.of(createUserRequest1, createUserRequest2)))
                .exchange()
                .expectStatus().isCreated();
        System.out.println("Users:");
        r2dbcEntityTemplate.select(User.class).all().subscribe(System.out::println);
        System.out.println("Addresses:");
        r2dbcEntityTemplate.select(Address.class).all().subscribe(System.out::println);
        r2dbcEntityTemplate.select(Address.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
        r2dbcEntityTemplate.select(User.class).all()
                .as(StepVerifier::create)
                .assertNext(Assertions::assertNotNull)
                .assertNext(Assertions::assertNotNull)
                .verifyComplete();
    }
}
