// src/test/java/com/sde2prep/userapi/service/UserServiceTest.java
package com.sde2prep.userapi.service;

import com.sde2prep.userapi.dto.*;
import com.sde2prep.userapi.exception.*;
import com.sde2prep.userapi.model.User;
import com.sde2prep.userapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock  // Creates mock instance
    private UserRepository userRepository;
    
    @InjectMocks  // Injects mocks into this instance
    private UserService userService;
    
    private User testUser;
    private UserCreateDTO createDTO;
    
    @BeforeEach  // Runs before each test
    void setUp() {
        testUser = new User("John Doe", "john@example.com", 25);
        testUser.setId(1L);
        
        createDTO = new UserCreateDTO("John Doe", "john@example.com", 25);
    }
    
    // Test 1: Get All Users - Success
    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Arrange
        User user2 = new User("Jane Doe", "jane@example.com", 30);
        user2.setId(2L);
        List<User> users = Arrays.asList(testUser, user2);
        
        when(userRepository.findAll()).thenReturn(users);
        
        // Act
        List<UserResponseDTO> result = userService.getAllUsers();
        
        // Assert
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Doe", result.get(1).getName());
        
        verify(userRepository, times(1)).findAll();
    }
    
    // Test 2: Get User By ID - Success
    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        
        // Act
        UserResponseDTO result = userService.getUserById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        
        verify(userRepository, times(1)).findById(1L);
    }
    
    // Test 3: Get User By ID - Not Found
    @Test
    void getUserById_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserById(999L);
        });
        
        verify(userRepository, times(1)).findById(999L);
    }
    
    // Test 4: Create User - Success
    @Test
    void createUser_WhenEmailDoesNotExist_ShouldCreateUser() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // Act
        UserResponseDTO result = userService.createUser(createDTO);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        
        verify(userRepository, times(1)).findByEmail("john@example.com");
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    // Test 5: Create User - Email Already Exists
    @Test
    void createUser_WhenEmailExists_ShouldThrowException() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        
        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> {
            userService.createUser(createDTO);
        });
        
        verify(userRepository, times(1)).findByEmail("john@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    // Test 6: Update User - Success
    @Test
    void updateUser_WhenUserExists_ShouldUpdateUser() {
        // Arrange
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setName("John Updated");
        updateDTO.setAge(26);
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // Act
        UserResponseDTO result = userService.updateUser(1L, updateDTO);
        
        // Assert
        assertNotNull(result);
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    // Test 7: Update User - Not Found
    @Test
    void updateUser_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setName("John Updated");
        
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.updateUser(999L, updateDTO);
        });
        
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }
    
    // Test 8: Delete User - Success
    @Test
    void deleteUser_WhenUserExists_ShouldDeleteUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        doNothing().when(userRepository).delete(any(User.class));
        
        // Act
        userService.deleteUser(1L);
        
        // Assert
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).delete(testUser);
    }
    
    // Test 9: Delete User - Not Found
    @Test
    void deleteUser_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteUser(999L);
        });
        
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).delete(any(User.class));
    }
}