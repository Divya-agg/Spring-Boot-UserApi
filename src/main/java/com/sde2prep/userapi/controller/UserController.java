package com.sde2prep.userapi.controller;

import com.sde2prep.userapi.dto.UserCreateDTO;
import com.sde2prep.userapi.dto.UserResponseDTO;
import com.sde2prep.userapi.dto.UserUpdateDTO;
import com.sde2prep.userapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
//        try{
//            User createdUser = userService.createUser(user);
//            //return ResponseEntity.ok(createdUser);
//            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
//        }
//        catch (RuntimeException e){
//            return ResponseEntity.status(HttpStatus.CONFLICT).build();
//        }
        UserResponseDTO createdUser = userService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO userDetails) {
//        try{
//            User updatedUser = userService.updateUser(id, userDetails);
//            return ResponseEntity.ok(updatedUser);
//        }
//        catch (RuntimeException e){
//            return ResponseEntity.notFound().build();
//        }
        UserResponseDTO updatedUser = userService.updateUser(id, userDetails);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
//        try{
//            userService.deleteUser(id);
//            return ResponseEntity.noContent().build();
//        }
//        catch (RuntimeException e){
//            return ResponseEntity.notFound().build();
//        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
