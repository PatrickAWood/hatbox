package com.pw.hatbox.domain.dto;

import com.pw.hatbox.domain.entity.Address;
import com.pw.hatbox.domain.entity.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateUserRequest {

    private String firstName;
    private String surname;
    private String street;
}
