package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelUpdateDTO {

    @Size(min = 3, max = 50)
    @Pattern(regexp = "(?s).*\\S.*")
    private String name;

    @Size(min = 6, max = 1000)
    private String description;

    @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$")
    private String framework;

    @Pattern(regexp = "(?s).*\\S.*")
    private String version;

    @URL
    @Size(min = 6, max = 200)
    private String artifactUrl;

    @PositiveOrZero
    private Integer downloads;

    private List<@NotBlank String> tags;
}