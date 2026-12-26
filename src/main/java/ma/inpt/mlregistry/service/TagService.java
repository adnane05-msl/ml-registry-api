package ma.inpt.mlregistry.service;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.PageResponseDTO;
import ma.inpt.mlregistry.repository.MLModelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagService {

    private final MLModelRepository modelRepository;

    @Transactional(readOnly = true)
    public PageResponseDTO<String> getAllTags(
            int page, int limit) {

        Pageable pageable = PageRequest.of(
                page - 1,
                limit
        );

        Page<String> tags =
                modelRepository.findAllTags(pageable);

        return new PageResponseDTO<>(
                tags.getContent(),
                tags.getTotalElements(),
                page,
                limit
        );
    }
}