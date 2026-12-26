package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EvaluationRepository
        extends JpaRepository<Evaluation, String> {

    Page<Evaluation> findByModelId(
            String modelId,
            Pageable pageable
    );

    Page<Evaluation> findByAuthorId(
            String authorId,
            Pageable pageable
    );
}