package ma.inpt.mlregistry.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelDTO {

    private String id;

    private String name;

    private String description;

    private String framework;

    private String version;

    private String artifactUrl;

    private Integer downloads;

    private List<String> tags;

    private LocalDateTime publishDate;

    private UserPreviewDTO owner;
}