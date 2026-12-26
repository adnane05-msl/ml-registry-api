package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LocationDTO {

    @Size(min = 5, max = 100)
    private String street;

    @Size(min = 2, max = 30)
    private String city;

    @Size(min = 2, max = 30)
    private String state;

    @Size(min = 2, max = 30)
    private String country;

    @Pattern(
            regexp = "^[+-](?:(?:0?[0-9]|1[0-3]):[0-5][0-9]|14:00)$",
            message = "Invalid timezone format"
    )
    private String timezone;
}