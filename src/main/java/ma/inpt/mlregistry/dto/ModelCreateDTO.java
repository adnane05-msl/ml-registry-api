package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelCreateDTO {

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    @Size(min = 6, max = 1000)
    private String description;

    @NotBlank
    @Pattern(regexp = "^(pytorch|tensorflow|sklearn|xgboost|other)$")
    private String framework;

    @NotBlank
    private String version;

    @URL
    @Size(min = 6, max = 200)
    private String artifactUrl;

    @Min(0)
    @Max(0)
    private Integer downloads = 0;

    private List<@NotBlank String> tags;

    @NotBlank
    private String owner;
}