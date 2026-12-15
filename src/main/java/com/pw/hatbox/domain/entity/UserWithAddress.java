package com.pw.hatbox.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserWithAddress {

    private String firstName;
    private String surname;
    private String street;

}
