package ma.inpt.mlregistry.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationDTO {

    private String id;

    private String metric;

    private Double value;

    private String datasetName;

    private String comment;

    private UserPreviewDTO author;

    private String model;

    private LocalDateTime publishDate;
}