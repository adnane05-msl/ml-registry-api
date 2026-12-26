package ma.inpt.mlregistry.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations")
@Getter
@Setter
@NoArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String metric;

    @Column(name = "metric_value", nullable = false)
    private Double value;

    @Column(length = 100)
    private String datasetName;

    @Column(length = 500)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private MLModel model;

    @Column(updatable = false)
    private LocalDateTime publishDate;

    @PrePersist
    public void prePersist() {
        publishDate = LocalDateTime.now();
    }
}