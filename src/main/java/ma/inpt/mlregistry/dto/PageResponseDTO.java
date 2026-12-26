package ma.inpt.mlregistry.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDTO<T> {

    private List<T> data;

    private long total;

    private int page;

    private int limit;
}