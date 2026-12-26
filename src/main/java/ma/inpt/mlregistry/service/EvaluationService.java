package ma.inpt.mlregistry.service;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.*;
import ma.inpt.mlregistry.mapper.EvaluationMapper;
import ma.inpt.mlregistry.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final MLModelRepository modelRepository;
    private final EvaluationMapper evaluationMapper;

    // Pagination et tri
    private Pageable createPageable(int page, int limit) {

        return PageRequest.of(
                page - 1,
                limit,
                Sort.by(Sort.Direction.DESC, "publishDate")
                        .and(Sort.by("id"))
        );
    }

    // Construction de la réponse paginée
    private PageResponseDTO<EvaluationDTO> buildPage(
            Page<Evaluation> evaluations,
            int page,
            int limit) {

        List<EvaluationDTO> data = evaluations.getContent()
                .stream()
                .map(evaluationMapper::toDTO)
                .toList();

        return new PageResponseDTO<>(
                data,
                evaluations.getTotalElements(),
                page,
                limit
        );
    }

    // Vérification du format des identifiants du corps JSON
    private String validateId(String id) {

        try {
            String uuid = UUID.fromString(id).toString();

            if (!uuid.equalsIgnoreCase(id)) {
                throw new IllegalArgumentException();
            }

            return uuid;

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "BODY_NOT_VALID"
            );
        }
    }

    // 1. Liste globale des évaluations
    @Transactional(readOnly = true)
    public PageResponseDTO<EvaluationDTO> getAllEvaluations(
            int page, int limit) {

        Pageable pageable = createPageable(page, limit);

        Page<Evaluation> evaluations =
                evaluationRepository.findAll(pageable);

        return buildPage(evaluations, page, limit);
    }

    // 2. Liste des évaluations par modèle
    @Transactional(readOnly = true)
    public PageResponseDTO<EvaluationDTO> getByModel(
            String modelId, int page, int limit) {

        if (!modelRepository.existsById(modelId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "RESOURCE_NOT_FOUND"
            );
        }

        Pageable pageable = createPageable(page, limit);

        Page<Evaluation> evaluations =
                evaluationRepository.findByModelId(
                        modelId, pageable
                );

        return buildPage(evaluations, page, limit);
    }

    // 3. Liste des évaluations par utilisateur
    @Transactional(readOnly = true)
    public PageResponseDTO<EvaluationDTO> getByUser(
            String userId, int page, int limit) {

        if (!userRepository.existsById(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "RESOURCE_NOT_FOUND"
            );
        }

        Pageable pageable = createPageable(page, limit);

        Page<Evaluation> evaluations =
                evaluationRepository.findByAuthorId(
                        userId, pageable
                );

        return buildPage(evaluations, page, limit);
    }

    // 4. Création d'une évaluation
    public EvaluationDTO createEvaluation(
            EvaluationCreateDTO dto) {

        String authorId = validateId(dto.getAuthor());
        String modelId = validateId(dto.getModel());

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ));

        MLModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ));

        Evaluation evaluation =
                evaluationMapper.toEntity(dto, author, model);

        Evaluation savedEvaluation =
                evaluationRepository.save(evaluation);

        return evaluationMapper.toDTO(savedEvaluation);
    }

    // 5. Suppression d'une évaluation
    public String deleteEvaluation(String id) {

        Evaluation evaluation =
                evaluationRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "RESOURCE_NOT_FOUND"
                                ));

        evaluationRepository.delete(evaluation);

        return id;
    }
}