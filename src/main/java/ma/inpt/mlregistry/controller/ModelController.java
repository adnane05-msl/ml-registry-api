package ma.inpt.mlregistry.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.service.ModelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;

    // 1. Liste globale des modèles
    @GetMapping("/models")
    public PageResponseDTO<ModelPreviewDTO> getAllModels(

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return modelService.getAllModels(page, limit);
    }

    // 2. Liste des modèles par utilisateur
    @GetMapping("/users/{id}/models")
    public PageResponseDTO<ModelPreviewDTO> getModelsByUser(

            @PathVariable UUID id,

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return modelService.getModelsByUser(
                id.toString(), page, limit
        );
    }

    // 3. Liste des modèles par tag
    @GetMapping("/tags/{tag}/models")
    public PageResponseDTO<ModelPreviewDTO> getModelsByTag(

            @PathVariable String tag,

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return modelService.getModelsByTag(
                tag, page, limit
        );
    }

    // 4. Consultation d'un modèle
    @GetMapping("/models/{id}")
    public ModelDTO getModelById(
            @PathVariable UUID id) {

        return modelService.getModelById(id.toString());
    }

    // 5. Création d'un modèle
    @PostMapping("/models")
    @ResponseStatus(HttpStatus.CREATED)
    public ModelDTO createModel(
            @Valid @RequestBody ModelCreateDTO dto) {

        return modelService.createModel(dto);
    }

    // 6. Modification d'un modèle
    @PatchMapping("/models/{id}")
    public ModelDTO updateModel(
            @PathVariable UUID id,
            @Valid @RequestBody ModelUpdateDTO dto) {

        return modelService.updateModel(
                id.toString(), dto
        );
    }

    // 7. Suppression d'un modèle
    @DeleteMapping("/models/{id}")
    public Map<String, String> deleteModel(
            @PathVariable UUID id) {

        return Map.of(
                "id",
                modelService.deleteModel(id.toString())
        );
    }
}