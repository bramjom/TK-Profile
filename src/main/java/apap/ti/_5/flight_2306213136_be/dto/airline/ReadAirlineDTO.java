package apap.ti._5.flight_2306213136_be.dto.airline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadAirlineDTO {
    private String id;       // airline code (e.g., GA, SQ)
    private String name;     // airline name
    private String country;  // home country
}


