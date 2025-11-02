// src/test/java/com/sde2prep/userapi/controller/UserControllerTest.java
package com.sde2prep.userapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sde2prep.userapi.dto.*;
import com.sde2prep.userapi.exception.*;
import com.sde2prep.userapi.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)  // Test only web layer
class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;  // Simulate HTTP requests
    
    @Autowired
    private ObjectMapper objectMapper;  // JSON serialization
    
    @MockitoBean  // Mock the service layer
    private UserService userService;
    
    private UserResponseDTO userResponse;
    private UserCreateDTO createDTO;
    private UserUpdateDTO updateDTO;
    
    @BeforeEach
    void setUp() {
        userResponse = new UserResponseDTO(1L, "John Doe", "john@example.com", 25);
        createDTO = new UserCreateDTO("John Doe", "john@example.com", 25);
        updateDTO = new UserUpdateDTO();
        updateDTO.setName("John Updated");
        updateDTO.setAge(26);
    }
    
    // Test 1: GET /api/users - Get All Users
    @Test
    void getAllUsers_ShouldReturnUserList() throws Exception {
        // Arrange
        UserResponseDTO user2 = new UserResponseDTO(2L, "Jane Doe", "jane@example.com", 30);
        List<UserResponseDTO> users = Arrays.asList(userResponse, user2);
        
        when(userService.getAllUsers()).thenReturn(users);
        
        // Act & Assert
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].name", is("John Doe")))
            .andExpect(jsonPath("$[1].name", is("Jane Doe")));
        
        verify(userService, times(1)).getAllUsers();
    }
    
    // Test 2: GET /api/users/{id} - Get User By ID - Success
    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() throws Exception {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(userResponse);
        
        // Act & Assert
        mockMvc.perform(get("/api/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john@example.com")))
            .andExpect(jsonPath("$.age", is(25)));
        
        verify(userService, times(1)).getUserById(1L);
    }
    
    // Test 3: GET /api/users/{id} - User Not Found
    @Test
    void getUserById_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        // Arrange
        when(userService.getUserById(999L))
            .thenThrow(new ResourceNotFoundException("User not found with id: 999"));
        
        // Act & Assert
        mockMvc.perform(get("/api/users/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)))
            .andExpect(jsonPath("$.error", is("NOT Found")))
            .andExpect(jsonPath("$.message", containsString("User not found")));
        
        verify(userService, times(1)).getUserById(999L);
    }
    
    // Test 4: POST /api/users - Create User - Success
    @Test
    void createUser_WithValidData_ShouldReturn201() throws Exception {
        // Arrange
        when(userService.createUser(any(UserCreateDTO.class))).thenReturn(userResponse);
        
        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john@example.com")));
        
        verify(userService, times(1)).createUser(any(UserCreateDTO.class));
    }
    
    // Test 5: POST /api/users - Create User - Validation Error
    @Test
    void createUser_WithInvalidData_ShouldReturn400() throws Exception {
        // Arrange - Create DTO with invalid data
        UserCreateDTO invalidDTO = new UserCreateDTO("J", "invalid-email", 15);
        
        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.error", is("Validation Failed")));
        
        verify(userService, never()).createUser(any(UserCreateDTO.class));
    }
    
    // Test 6: POST /api/users - Email Already Exists
    @Test
    void createUser_WhenEmailExists_ShouldReturn409() throws Exception {
        // Arrange
        when(userService.createUser(any(UserCreateDTO.class)))
            .thenThrow(new EmailAlreadyExistsException("Email already exists"));
        
        // Act & Assert
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status", is(409)))
            .andExpect(jsonPath("$.error", is("Conflict")));
        
        verify(userService, times(1)).createUser(any(UserCreateDTO.class));
    }
    
    // Test 7: PUT /api/users/{id} - Update User - Success
    @Test
    void updateUser_WithValidData_ShouldReturn200() throws Exception {
        // Arrange
        UserResponseDTO updatedResponse = new UserResponseDTO(
            1L, "John Updated", "john@example.com", 26);
        when(userService.updateUser(anyLong(), any(UserUpdateDTO.class)))
            .thenReturn(updatedResponse);
        
        // Act & Assert
        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("John Updated")))
            .andExpect(jsonPath("$.age", is(26)));
        
        verify(userService, times(1)).updateUser(anyLong(), any(UserUpdateDTO.class));
    }
    
    // Test 8: PUT /api/users/{id} - User Not Found
    @Test
    void updateUser_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        // Arrange
        when(userService.updateUser(anyLong(), any(UserUpdateDTO.class)))
            .thenThrow(new ResourceNotFoundException("User not found"));
        
        // Act & Assert
        mockMvc.perform(put("/api/users/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isNotFound());
        
        verify(userService, times(1)).updateUser(anyLong(), any(UserUpdateDTO.class));
    }
    
    // Test 9: DELETE /api/users/{id} - Success
    @Test
    void deleteUser_WhenUserExists_ShouldReturn204() throws Exception {
        // Arrange
        doNothing().when(userService).deleteUser(1L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/users/1"))
            .andExpect(status().isNoContent());
        
        verify(userService, times(1)).deleteUser(1L);
    }
    
    // Test 10: DELETE /api/users/{id} - User Not Found
    @Test
    void deleteUser_WhenUserDoesNotExist_ShouldReturn404() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("User not found"))
            .when(userService).deleteUser(999L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/users/999"))
            .andExpect(status().isNotFound());
        
        verify(userService, times(1)).deleteUser(999L);
    }
}