package apap.ti._5.flight_2306213136_be.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import apap.ti._5.flight_2306213136_be.model.auth.Role;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RegisterUserRequestDTO {
    private String username;
    private String password;
    private String name;
    private String email;
    private Boolean gender;
    private String userType; 
    private Role role;
}

