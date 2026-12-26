package ma.inpt.mlregistry.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    private String street;
    private String city;
    private String state;
    private String country;
    private String timezone;
}