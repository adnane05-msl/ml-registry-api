package ma.inpt.mlregistry.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelPreviewDTO {

    private String id;

    private String name;

    private String description;

    private String framework;

    private String version;

    private Integer downloads;

    private List<String> tags;

    private LocalDateTime publishDate;

    private UserPreviewDTO owner;
}