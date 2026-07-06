package com.erasm.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank
    @Email(message = "Email must be a valid address")
    private String email;

    @NotBlank
    @Size(min = 8, message = "Password minimum 8 characters")
    private String password;

    @NotBlank
    private String fullName;

    @NotBlank(message = "Role mandatory")
    private String roleName; // ADMIN, DELIVERY_MANAGER, RESOURCE_MANAGER, EMPLOYEE, AUDITOR
}
