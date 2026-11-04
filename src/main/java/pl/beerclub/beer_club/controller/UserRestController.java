package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@RestController
@Tag(name = "Users", description = "Endpoints for user management")
public class UserRestController {
    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get current user profile", description = "Retrieve profile details of the authenticated user")
    @GetMapping("/api/users/me")
    public ResponseEntity<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return userService.getUserByUsername(authentication.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get list of users", description = "Retrieve all users or filter by role (Admin)")
    @GetMapping({"/api/users", "/api/admin/users"})
    public List<User> getUsers(@RequestParam(required = false) Role role) {
        if (role != null) {
            return userService.getUsersByRole(role);
        }
        return userService.getAllUsers();
    }

    @Operation(summary = "Get user by ID", description = "Retrieve user details by ID")
    @GetMapping({"/api/users/{id}", "/api/admin/users/{id}"})
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create user", description = "Register or add a new user")
    @PostMapping({"/api/users", "/api/admin/users"})
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update user", description = "Update user details by ID")
    @PutMapping({"/api/users/{id}", "/api/admin/users/{id}"})
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User user) {
        return userService.updateUser(id, user)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Add points to user", description = "Increase user's loyalty points")
    @PostMapping({"/api/users/{id}/points", "/api/admin/users/{id}/points"})
    public ResponseEntity<User> addPoints(@PathVariable String id, @RequestParam int points) {
        return userService.addPointsToUser(id, points)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete user", description = "Remove user by ID (Admin)")
    @DeleteMapping({"/api/users/{id}", "/api/admin/users/{id}"})
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
