package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.entity.MLModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MLModelRepository extends JpaRepository<MLModel, String> {

    // Liste des modèles par utilisateur
    Page<MLModel> findByOwnerId(
            String ownerId,
            Pageable pageable
    );

    // Liste des modèles par tag
    @Query("""
            SELECT m FROM MLModel m
            WHERE :tag MEMBER OF m.tags
            """)
    Page<MLModel> findByTag(
            @Param("tag") String tag,
            Pageable pageable
    );

    // Liste des tags distincts avec pagination
    @Query(
            value = """
                    SELECT DISTINCT tag
                    FROM model_tags
                    ORDER BY tag ASC
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT tag)
                    FROM model_tags
                    """,
            nativeQuery = true
    )
    Page<String> findAllTags(Pageable pageable);

}