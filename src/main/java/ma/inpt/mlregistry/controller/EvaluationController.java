package ma.inpt.mlregistry.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.service.EvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    // 1. Liste globale des évaluations
    @GetMapping("/evaluations")
    public PageResponseDTO<EvaluationDTO> getAllEvaluations(

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return evaluationService.getAllEvaluations(
                page, limit
        );
    }

    // 2. Évaluations d'un modèle
    @GetMapping("/models/{id}/evaluations")
    public PageResponseDTO<EvaluationDTO> getByModel(

            @PathVariable UUID id,

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return evaluationService.getByModel(
                id.toString(), page, limit
        );
    }

    // 3. Évaluations d'un utilisateur
    @GetMapping("/users/{id}/evaluations")
    public PageResponseDTO<EvaluationDTO> getByUser(

            @PathVariable UUID id,

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return evaluationService.getByUser(
                id.toString(), page, limit
        );
    }

    // 4. Création d'une évaluation
    @PostMapping("/evaluations")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationDTO createEvaluation(
            @Valid @RequestBody EvaluationCreateDTO dto) {

        return evaluationService.createEvaluation(dto);
    }

    // 5. Suppression d'une évaluation
    @DeleteMapping("/evaluations/{id}")
    public Map<String, String> deleteEvaluation(
            @PathVariable UUID id) {

        return Map.of(
                "id",
                evaluationService.deleteEvaluation(id.toString())
        );
    }
}