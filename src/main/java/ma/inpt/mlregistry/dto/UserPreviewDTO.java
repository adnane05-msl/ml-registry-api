package ma.inpt.mlregistry.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPreviewDTO {

    private String id;

    private String title;

    private String firstName;

    private String lastName;

    private String picture;
}