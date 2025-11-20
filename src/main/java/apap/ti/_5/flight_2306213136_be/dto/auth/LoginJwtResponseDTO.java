package apap.ti._5.flight_2306213136_be.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginJwtResponseDTO {
    private String token;
    private UUID id;
    private String username;
    private String email;
    private String name;
    private String userType;
    private String role;
    private Long saldo; 
}
