package com.project.fitness.DTO;

import com.project.fitness.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestUser {
    private String id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email Invalid ")
    private String email;


    private String password ;
    private String firstName;
    private String lastName;
    private UserRole role;

}
