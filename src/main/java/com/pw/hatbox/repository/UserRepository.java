package com.pw.hatbox.repository;

import com.pw.hatbox.domain.entity.User;
import com.pw.hatbox.domain.entity.UserWithAddress;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

    @Query("""
            SELECT firstName, surname, street 
            FROM person p INNER JOIN address a 
            ON p.id=a.personId""")
    Flux<UserWithAddress> findUsersWithAddress();
}
