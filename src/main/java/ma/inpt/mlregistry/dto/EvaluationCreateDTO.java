package ma.inpt.mlregistry.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationCreateDTO {

    @NotBlank
    @Pattern(regexp = "^(accuracy|f1|auc|rmse|mae)$")
    private String metric;

    @NotNull
    private Double value;

    @Size(min = 2, max = 100)
    private String datasetName;

    @Size(min = 2, max = 500)
    private String comment;

    @NotBlank
    private String author;

    @NotBlank
    private String model;

    @AssertTrue(message = "Invalid value for this metric")
    public boolean isMetricValueValid() {

        if (metric == null || value == null) {
            return true;
        }

        if (!Double.isFinite(value)) {
            return false;
        }

        return switch (metric) {
            case "accuracy", "f1", "auc" ->
                    value >= 0 && value <= 1;

            case "rmse", "mae" ->
                    value >= 0;

            default -> false;
        };
    }
}