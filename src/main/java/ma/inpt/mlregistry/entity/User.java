package ma.inpt.mlregistry.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String title;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, updatable = false)
    private String email;

    private String organization;

    private LocalDate dateOfBirth;

    @Column(updatable = false)
    private LocalDateTime registerDate;

    private String phone;

    private String picture;

    @Embedded
    private Location location;

    @OneToMany(mappedBy = "owner",
            cascade = CascadeType.REMOVE)
    private List<MLModel> models = new ArrayList<>();

    @OneToMany(mappedBy = "author",
            cascade = CascadeType.REMOVE)
    private List<Evaluation> evaluations = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        registerDate = LocalDateTime.now();
    }
}