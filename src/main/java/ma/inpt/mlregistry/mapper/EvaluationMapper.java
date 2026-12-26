package ma.inpt.mlregistry.mapper;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.*;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EvaluationMapper {

    private final UserMapper userMapper;

    // Conversion Entity vers DTO
    public EvaluationDTO toDTO(Evaluation evaluation) {

        return new EvaluationDTO(
                evaluation.getId(),
                evaluation.getMetric(),
                evaluation.getValue(),
                evaluation.getDatasetName(),
                evaluation.getComment(),
                userMapper.toPreview(evaluation.getAuthor()),
                evaluation.getModel().getId(),
                evaluation.getPublishDate()
        );
    }

    // Conversion DTO vers Entity
    public Evaluation toEntity(
            EvaluationCreateDTO dto,
            User author,
            MLModel model) {

        Evaluation evaluation = new Evaluation();

        evaluation.setMetric(dto.getMetric());
        evaluation.setValue(dto.getValue());
        evaluation.setDatasetName(dto.getDatasetName());
        evaluation.setComment(dto.getComment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);

        return evaluation;
    }
}