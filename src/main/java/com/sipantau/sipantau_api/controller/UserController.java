package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;

import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.service.UserService;

import com.sipantau.sipantau_api.dto.CreateUserRequest;
import com.sipantau.sipantau_api.dto.UpdateUserRequest;
import com.sipantau.sipantau_api.dto.ChangePasswordRequest;
import com.sipantau.sipantau_api.dto.ResetPasswordRequest;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('Admin')")
    public List<User> getAllUser() {
        return userService.getAllUser();
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public User createUser(
            @RequestBody CreateUserRequest request) {

        return userService.saveUser(request);
    }

    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> changePassword(
            @RequestBody ChangePasswordRequest request) {

        userService.changePassword(request);

        return ResponseEntity.ok(
                "Password berhasil diubah");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public User getUserById(@PathVariable Integer id) {
        return userService.getUserById(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<String> deleteUser(
            @PathVariable Integer id) {

        userService.deleteUser(id);

        return ResponseEntity.ok(
                "Data pengguna berhasil dihapus");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public User updateUser(
            @PathVariable Integer id,
            @RequestBody UpdateUserRequest request) {

        return userService.updateUser(id, request);
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<String> resetPassword(
            @PathVariable Integer id,
            @RequestBody ResetPasswordRequest request) {

        userService.resetPassword(id, request);

        return ResponseEntity.ok(
                "Password user berhasil di-reset");
    }
}
