package com.sde2prep.userapi.util;

import com.sde2prep.userapi.dto.UserCreateDTO;
import com.sde2prep.userapi.dto.UserResponseDTO;
import com.sde2prep.userapi.dto.UserUpdateDTO;
import com.sde2prep.userapi.model.User;

public class UserMapper {

    //DTO to Entity
    public static User toEntity(UserCreateDTO userDTO) {
        if (userDTO == null) {
            return null;
        }
        User user = new User();
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());
        user.setAge(userDTO.getAge());
        return user;
    }

    //Entity to ResponseDTO
    public static UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge()
        );
    }

    //Update Entity from DTO (only non-null fields)
    public static void updateEntityFromDTO(User user, UserUpdateDTO userDTO) {
        if (userDTO.getName() != null) {
            user.setName(userDTO.getName());
        }
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getAge() != null) {
            user.setAge(userDTO.getAge());
        }
    }

}
