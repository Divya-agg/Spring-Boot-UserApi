package com.sde2prep.userapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public class UserUpdateDTO {

    @Setter
    @Getter
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @Setter
    @Getter
    @Min(value = 18, message = "Age should not be less than 18")
    @Max(value = 100, message = "Age should not be greater than 100")
    private Integer age;

    @Setter
    @Getter
    @Email(message = "Email should be valid")
    private String email;

    public UserUpdateDTO() {
    }

}
