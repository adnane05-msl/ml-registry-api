package ma.inpt.mlregistry.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserFullDTO {

    private String id;

    private String title;

    private String firstName;

    private String lastName;

    private String email;

    private String organization;

    private LocalDate dateOfBirth;

    private LocalDateTime registerDate;

    private String phone;

    private String picture;

    private LocationDTO location;
}