package ma.inpt.mlregistry.mapper;

import ma.inpt.mlregistry.dto.*;
import ma.inpt.mlregistry.entity.Location;
import ma.inpt.mlregistry.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserPreviewDTO toPreview(User user) {
        return new UserPreviewDTO(
                user.getId(),
                user.getTitle(),
                user.getFirstName(),
                user.getLastName(),
                user.getPicture()
        );
    }

    public UserFullDTO toFull(User user) {
        return new UserFullDTO(
                user.getId(),
                user.getTitle(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getOrganization(),
                user.getDateOfBirth(),
                user.getRegisterDate(),
                user.getPhone(),
                user.getPicture(),
                toLocationDTO(user.getLocation())
        );
    }

    public LocationDTO toLocationDTO(Location location) {

        if (location == null) {
            return null;
        }

        return new LocationDTO(
                location.getStreet(),
                location.getCity(),
                location.getState(),
                location.getCountry(),
                location.getTimezone()
        );
    }

    public Location toLocation(LocationDTO dto) {

        if (dto == null) {
            return null;
        }

        return new Location(
                dto.getStreet(),
                dto.getCity(),
                dto.getState(),
                dto.getCountry(),
                dto.getTimezone()
        );
    }

    public User toEntity(UserCreateDTO dto) {

        User user = new User();

        user.setTitle(dto.getTitle());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setOrganization(dto.getOrganization());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setPhone(dto.getPhone());
        user.setPicture(dto.getPicture());
        user.setLocation(toLocation(dto.getLocation()));

        return user;
    }
}