package ma.inpt.mlregistry.service;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.MLModel;
import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.mapper.ModelMapper;
import ma.inpt.mlregistry.repository.MLModelRepository;
import ma.inpt.mlregistry.repository.UserRepository;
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
public class ModelService {

    private final MLModelRepository modelRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // Pagination et tri par date de publication
    private Pageable createPageable(int page, int limit) {

        return PageRequest.of(
                page - 1,
                limit,
                Sort.by(Sort.Direction.DESC, "publishDate")
                        .and(Sort.by("id"))
        );
    }

    // Construction de la réponse paginée
    private PageResponseDTO<ModelPreviewDTO> buildPage(
            Page<MLModel> models,
            int page,
            int limit) {

        List<ModelPreviewDTO> data = models.getContent()
                .stream()
                .map(modelMapper::toPreview)
                .toList();

        return new PageResponseDTO<>(
                data,
                models.getTotalElements(),
                page,
                limit
        );
    }

    // Recherche d'un modèle
    private MLModel findModel(String id) {

        return modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ));
    }

    // Recherche du propriétaire
    private User findOwner(String id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ));
    }

    // 1. Liste globale des modèles
    @Transactional(readOnly = true)
    public PageResponseDTO<ModelPreviewDTO> getAllModels(
            int page, int limit) {

        Pageable pageable = createPageable(page, limit);

        Page<MLModel> models =
                modelRepository.findAll(pageable);

        return buildPage(models, page, limit);
    }

    // 2. Liste des modèles par utilisateur
    @Transactional(readOnly = true)
    public PageResponseDTO<ModelPreviewDTO> getModelsByUser(
            String userId, int page, int limit) {

        findOwner(userId);

        Pageable pageable = createPageable(page, limit);

        Page<MLModel> models =
                modelRepository.findByOwnerId(userId, pageable);

        return buildPage(models, page, limit);
    }

    // 3. Liste des modèles par tag
    @Transactional(readOnly = true)
    public PageResponseDTO<ModelPreviewDTO> getModelsByTag(
            String tag, int page, int limit) {

        Pageable pageable = createPageable(page, limit);

        Page<MLModel> models =
                modelRepository.findByTag(tag, pageable);

        return buildPage(models, page, limit);
    }

    // 4. Consultation d'un modèle par ID
    @Transactional(readOnly = true)
    public ModelDTO getModelById(String id) {

        return modelMapper.toFull(findModel(id));
    }

    // 5. Création d'un modèle
    public ModelDTO createModel(ModelCreateDTO dto) {

        String ownerId;

        try {
            ownerId = UUID.fromString(dto.getOwner()).toString();

            if (!ownerId.equalsIgnoreCase(dto.getOwner())) {
                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "BODY_NOT_VALID"
            );
        }

        User owner = findOwner(ownerId);

        MLModel model = modelMapper.toEntity(dto, owner);

        MLModel savedModel = modelRepository.save(model);

        return modelMapper.toFull(savedModel);
    }

    // 6. Modification d'un modèle
    public ModelDTO updateModel(
            String id, ModelUpdateDTO dto) {

        MLModel model = findModel(id);

        if (dto.getName() != null)
            model.setName(dto.getName());

        if (dto.getDescription() != null)
            model.setDescription(dto.getDescription());

        if (dto.getFramework() != null)
            model.setFramework(dto.getFramework());

        if (dto.getVersion() != null)
            model.setVersion(dto.getVersion());

        if (dto.getArtifactUrl() != null)
            model.setArtifactUrl(dto.getArtifactUrl());

        if (dto.getDownloads() != null)
            model.setDownloads(dto.getDownloads());

        if (dto.getTags() != null) {
            model.getTags().clear();
            model.getTags().addAll(dto.getTags());
        }

        return modelMapper.toFull(
                modelRepository.save(model)
        );
    }

    // 7. Suppression d'un modèle
    public String deleteModel(String id) {

        MLModel model = findModel(id);

        modelRepository.delete(model);

        return id;
    }
}