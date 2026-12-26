package ma.inpt.mlregistry.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ml_models")
@Getter
@Setter
@NoArgsConstructor
public class MLModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String framework;

    @Column(nullable = false)
    private String version;

    @Column(length = 200)
    private String artifactUrl;

    private Integer downloads = 0;

    @ElementCollection
    @CollectionTable(
            name = "model_tags",
            joinColumns = @JoinColumn(name = "model_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime publishDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "owner_id",
            nullable = false,
            updatable = false
    )
    private User owner;

    @OneToMany(mappedBy = "model",
            cascade = CascadeType.REMOVE)
    private List<Evaluation> evaluations = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        publishDate = LocalDateTime.now();
    }
}