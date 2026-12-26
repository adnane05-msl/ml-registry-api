package ma.inpt.mlregistry.service;

import lombok.RequiredArgsConstructor;
import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.Location;
import ma.inpt.mlregistry.entity.User;
import ma.inpt.mlregistry.mapper.UserMapper;
import ma.inpt.mlregistry.repository.UserRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // 1. Liste des utilisateurs
    @Transactional(readOnly = true)
    public PageResponseDTO<UserPreviewDTO> getAllUsers(
            int page, int limit) {

        Pageable pageable = PageRequest.of(
                page - 1,
                limit,
                Sort.by(Sort.Direction.DESC, "registerDate")
                        .and(Sort.by("id"))
        );

        Page<User> users = userRepository.findAll(pageable);

        List<UserPreviewDTO> data = users.getContent()
                .stream()
                .map(userMapper::toPreview)
                .toList();

        return new PageResponseDTO<>(
                data,
                users.getTotalElements(),
                page,
                limit
        );
    }

    // Recherche interne d'un utilisateur
    private User findUser(String id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RESOURCE_NOT_FOUND"
                ));
    }

    // 2. Consultation par identifiant
    @Transactional(readOnly = true)
    public UserFullDTO getUserById(String id) {

        return userMapper.toFull(findUser(id));
    }

    // 3. Création d'un utilisateur
    public UserFullDTO createUser(UserCreateDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "BODY_NOT_VALID"
            );
        }

        User user = userMapper.toEntity(dto);

        User savedUser = userRepository.save(user);

        return userMapper.toFull(savedUser);
    }

    // 4. Modification partielle
    public UserFullDTO updateUser(
            String id, UserUpdateDTO dto) {

        User user = findUser(id);

        if (dto.getTitle() != null)
            user.setTitle(dto.getTitle());

        if (dto.getFirstName() != null)
            user.setFirstName(dto.getFirstName());

        if (dto.getLastName() != null)
            user.setLastName(dto.getLastName());

        if (dto.getOrganization() != null)
            user.setOrganization(dto.getOrganization());

        if (dto.getDateOfBirth() != null)
            user.setDateOfBirth(dto.getDateOfBirth());

        if (dto.getPhone() != null)
            user.setPhone(dto.getPhone());

        if (dto.getPicture() != null)
            user.setPicture(dto.getPicture());

        if (dto.getLocation() != null) {

            Location location = user.getLocation();

            if (location == null) {
                location = new Location();
            }

            LocationDTO loc = dto.getLocation();

            if (loc.getStreet() != null)
                location.setStreet(loc.getStreet());

            if (loc.getCity() != null)
                location.setCity(loc.getCity());

            if (loc.getState() != null)
                location.setState(loc.getState());

            if (loc.getCountry() != null)
                location.setCountry(loc.getCountry());

            if (loc.getTimezone() != null)
                location.setTimezone(loc.getTimezone());

            user.setLocation(location);
        }

        return userMapper.toFull(userRepository.save(user));
    }

    // 5. Suppression d'un utilisateur
    public String deleteUser(String id) {

        User user = findUser(id);

        userRepository.delete(user);

        return id;
    }
}