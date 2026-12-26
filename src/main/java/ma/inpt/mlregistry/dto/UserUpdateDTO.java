package ma.inpt.mlregistry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @Pattern(regexp = "^(mr|miss|dr|)$")
    private String title;

    @Size(min = 2, max = 50)
    @Pattern(regexp = "(?s).*\\S.*")
    private String firstName;

    @Size(min = 2, max = 50)
    @Pattern(regexp = "(?s).*\\S.*")
    private String lastName;

    @Size(min = 2, max = 100)
    private String organization;

    @PastOrPresent
    private LocalDate dateOfBirth;

    private String phone;

    @URL
    private String picture;

    @Valid
    private LocationDTO location;

    @AssertTrue(message = "Birth date must be on or after 1900-01-01")
    public boolean isBirthDateValid() {
        return dateOfBirth == null ||
                !dateOfBirth.isBefore(LocalDate.of(1900, 1, 1));
    }
}