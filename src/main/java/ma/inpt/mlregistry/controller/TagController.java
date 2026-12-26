package ma.inpt.mlregistry.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.PageResponseDTO;
import ma.inpt.mlregistry.service.TagService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public PageResponseDTO<String> getAllTags(

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return tagService.getAllTags(page, limit);
    }
}