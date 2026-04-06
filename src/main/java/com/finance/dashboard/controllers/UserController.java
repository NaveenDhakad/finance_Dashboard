package com.finance.dashboard.controllers;

import com.finance.dashboard.dtos.request.CreateUserRequest;
import com.finance.dashboard.dtos.request.UpdateUserRequest;
import com.finance.dashboard.dtos.response.ApiResponse;
import com.finance.dashboard.dtos.response.UserResponse;
import com.finance.dashboard.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse user = userService.createUser(request);
        ApiResponse<UserResponse> res = ApiResponse.success("User created successfully", user, HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        ApiResponse<UserResponse> res = ApiResponse.success("User fetched successfully", user, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Page<UserResponse> users = userService.getAllUsers(PageRequest.of(page, size, Sort.by(sortBy)));
        ApiResponse<Page<UserResponse>> res = ApiResponse.success("Users fetched successfully", users, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        UserResponse user = userService.updateUser(id, request);
        ApiResponse<UserResponse> res = ApiResponse.success("User updated successfully", user, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        ApiResponse<String> res = ApiResponse.success("User deactivated successfully", "Success", HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }
}
