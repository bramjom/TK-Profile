package apap.ti._5.flight_2306213136_be.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateUserRequestDTO {
    private String username;
    private String name;
    private String password;
    private String email;
    private Boolean gender;
    private Long saldo; // Only for superadmin updating customer
}

