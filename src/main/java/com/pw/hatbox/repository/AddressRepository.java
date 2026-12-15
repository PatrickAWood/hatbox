package com.pw.hatbox.repository;

import com.pw.hatbox.domain.entity.Address;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface AddressRepository extends ReactiveCrudRepository<Address, Long> {

}
