package com.sde2prep.userapi.service;

import com.sde2prep.userapi.dto.UserCreateDTO;
import com.sde2prep.userapi.dto.UserResponseDTO;
import com.sde2prep.userapi.dto.UserUpdateDTO;
import com.sde2prep.userapi.exception.EmailAlreadyExistsException;
import com.sde2prep.userapi.exception.ResourceNotFoundException;
import com.sde2prep.userapi.model.User;
import com.sde2prep.userapi.repository.UserRepository;
import com.sde2prep.userapi.util.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public UserResponseDTO createUser(UserCreateDTO dto) {
        Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
        if (existingUser.isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists: " + dto.getEmail());
        }
        User user = UserMapper.toEntity(dto);
        User saved = userRepository.save(user);
        return UserMapper.toResponseDTO(saved);
    }

    public UserResponseDTO updateUser(Long id, UserUpdateDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        UserMapper.updateEntityFromDTO(user, dto);
        User updated = userRepository.save(user);
        return UserMapper.toResponseDTO(updated);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id
                ));
        return UserMapper.toResponseDTO(user);
    }
}
