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
@Table(name = "customers")
public class Customer extends User {

    @Column(nullable = false)
    @Builder.Default
    private Long saldo = 0L;
}
