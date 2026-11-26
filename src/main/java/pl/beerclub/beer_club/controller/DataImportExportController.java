package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pl.beerclub.beer_club.dto.UserExportDto;
import pl.beerclub.beer_club.dto.UserImportDto;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.BeerService;
import pl.beerclub.beer_club.service.UserService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/admin/data")
@Tag(name = "Import and export", description = "JSON backup for beers and users (admin only)")
public class DataImportExportController {
    private static final Set<Role> IMPORTABLE_ROLES = Set.of(Role.ROLE_CLIENT, Role.ROLE_ADMIN);

    private final BeerService beerService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataImportExportController(BeerService beerService, UserService userService,
                                      UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.beerService = beerService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping(value = "/beers/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export beers to JSON")
    public ResponseEntity<List<Beer>> exportBeers() {
        return jsonFile("beers.json", beerService.getAllBeers());
    }

    @PostMapping(value = "/beers/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import beers from JSON")
    public ResponseEntity<Map<String, Integer>> importBeers(@RequestBody List<Beer> beers) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("imported", beerService.importBeers(beers).size()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping(value = "/users/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export user profiles to JSON without passwords")
    public ResponseEntity<List<UserExportDto>> exportUsers() {
        List<UserExportDto> users = userService.getAllUsers().stream()
                .map(user -> new UserExportDto(user.getUsername(), user.getEmail(), user.getName(),
                        user.getPoints(), user.getRoles() == null ? Set.of() : Set.copyOf(user.getRoles())))
                .toList();
        return jsonFile("users.json", users);
    }

    @PostMapping(value = "/users/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import or update user profiles from JSON")
    public ResponseEntity<Map<String, Integer>> importUsers(@RequestBody List<UserImportDto> imports) {
        if (imports == null || imports.isEmpty()) {
            throw badRequest("The JSON file must contain at least one user.");
        }

        Set<String> usernamesInFile = new HashSet<>();
        Set<String> emailsInFile = new HashSet<>();
        List<User> preparedUsers = new ArrayList<>();
        int created = 0;
        int updated = 0;
        for (UserImportDto input : imports) {
            validateUser(input, usernamesInFile, emailsInFile);
            User existing = userRepository.findByUsername(input.username()).orElse(null);
            User emailOwner = userRepository.findByEmail(input.email()).orElse(null);
            if (emailOwner != null && !emailOwner.getUsername().equals(input.username())) {
                throw badRequest("Email is already used by another username: " + input.email());
            }
            if (existing == null && (input.password() == null || input.password().isBlank()
                    || input.password().length() < 8)) {
                throw badRequest("New users must have a password of at least 8 characters.");
            }

            Set<Role> roles = input.roles() == null || input.roles().isEmpty()
                    ? Set.of(Role.ROLE_CLIENT) : Set.copyOf(input.roles());
            User user = existing == null
                    ? new User(null, input.username(), input.email(), passwordEncoder.encode(input.password()),
                            input.name(), input.points(), roles)
                    : existing;
            if (existing != null) {
                user.setEmail(input.email());
                user.setName(input.name());
                user.setPoints(input.points());
                user.setRoles(roles);
                if (input.password() != null && !input.password().isBlank()) {
                    if (input.password().length() < 8) {
                        throw badRequest("Passwords must contain at least 8 characters.");
                    }
                    user.setPassword(passwordEncoder.encode(input.password()));
                }
                updated++;
            } else {
                created++;
            }
            preparedUsers.add(user);
        }
        userRepository.saveAll(preparedUsers);
        return ResponseEntity.ok(Map.of("created", created, "updated", updated));
    }

    private void validateUser(UserImportDto input, Set<String> usernames, Set<String> emails) {
        if (input == null || isBlank(input.username()) || isBlank(input.email()) || isBlank(input.name())) {
            throw badRequest("Every user must have a username, email, and name.");
        }
        if (input.points() < 0) {
            throw badRequest("User points cannot be negative.");
        }
        if (!usernames.add(input.username()) || !emails.add(input.email())) {
            throw badRequest("The JSON file contains duplicate usernames or emails.");
        }
        if (input.roles() != null && !IMPORTABLE_ROLES.containsAll(input.roles())) {
            throw badRequest("Only ROLE_CLIENT and ROLE_ADMIN can be imported.");
        }
        if (input.password() != null && !input.password().isBlank() && input.password().length() < 8) {
            throw badRequest("Passwords must contain at least 8 characters.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private <T> ResponseEntity<T> jsonFile(String filename, T body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(body);
    }
}
