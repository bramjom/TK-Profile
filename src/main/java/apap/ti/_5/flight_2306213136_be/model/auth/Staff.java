package apap.ti._5.flight_2306213136_be.model.auth;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "staff")
public class Staff extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}
