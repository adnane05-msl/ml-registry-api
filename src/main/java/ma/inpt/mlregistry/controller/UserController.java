package ma.inpt.mlregistry.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 1. Liste des utilisateurs
    @GetMapping
    public PageResponseDTO<UserPreviewDTO> getAllUsers(

            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int limit) {

        return userService.getAllUsers(page, limit);
    }

    // 2. Consultation par identifiant
    @GetMapping("/{id}")
    public UserFullDTO getUserById(
            @PathVariable UUID id) {

        return userService.getUserById(id.toString());
    }

    // 3. Création
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserFullDTO createUser(
            @Valid @RequestBody UserCreateDTO dto) {

        return userService.createUser(dto);
    }

    // 4. Modification partielle
    @PatchMapping("/{id}")
    public UserFullDTO updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateDTO dto) {

        return userService.updateUser(id.toString(), dto);
    }

    // 5. Suppression
    @DeleteMapping("/{id}")
    public Map<String, String> deleteUser(
            @PathVariable UUID id) {

        return Map.of(
                "id",
                userService.deleteUser(id.toString())
        );
    }
}