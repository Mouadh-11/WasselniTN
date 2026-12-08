package tn.wasselni.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Size(min = 2, max = 80) private String firstName;
    @NotBlank @Size(min = 2, max = 80) private String lastName;
    @NotBlank @Email private String email;
    @NotBlank @Size(min = 8) private String password;
    private String phone;
}
