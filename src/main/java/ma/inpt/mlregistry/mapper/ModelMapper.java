package ma.inpt.mlregistry.mapper;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.MLModel;
import ma.inpt.mlregistry.entity.User;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class ModelMapper {

    private final UserMapper userMapper;

    // Conversion vers ModelPreviewDTO
    public ModelPreviewDTO toPreview(MLModel model) {

        String description = model.getDescription();

        if (description != null && description.length() > 50) {
            description = description.substring(0, 50);
        }

        return new ModelPreviewDTO(
                model.getId(),
                model.getName(),
                description,
                model.getFramework(),
                model.getVersion(),
                model.getDownloads(),
                new ArrayList<>(model.getTags()),
                model.getPublishDate(),
                userMapper.toPreview(model.getOwner())
        );
    }

    // Conversion vers ModelDTO
    public ModelDTO toFull(MLModel model) {

        return new ModelDTO(
                model.getId(),
                model.getName(),
                model.getDescription(),
                model.getFramework(),
                model.getVersion(),
                model.getArtifactUrl(),
                model.getDownloads(),
                new ArrayList<>(model.getTags()),
                model.getPublishDate(),
                userMapper.toPreview(model.getOwner())
        );
    }

    // Conversion vers l'entité MLModel
    public MLModel toEntity(ModelCreateDTO dto, User owner) {

        MLModel model = new MLModel();

        model.setName(dto.getName());
        model.setDescription(dto.getDescription());
        model.setFramework(dto.getFramework());
        model.setVersion(dto.getVersion());
        model.setArtifactUrl(dto.getArtifactUrl());
        model.setDownloads(0);
        model.setOwner(owner);

        if (dto.getTags() != null) {
            model.setTags(new ArrayList<>(dto.getTags()));
        }

        return model;
    }
}