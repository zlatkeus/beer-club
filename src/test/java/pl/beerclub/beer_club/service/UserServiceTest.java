package pl.beerclub.beer_club.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("u1", "anna", "anna@gmail.com", "pass123", "Anna", 50, new HashSet<>(Set.of(Role.ROLE_CLIENT)));
    }

    @Test
    @DisplayName("Should return all users")
    void shouldReturnAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<User> users = userService.getAllUsers();

        assertEquals(1, users.size());
        assertEquals("anna", users.get(0).getUsername());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return user by ID when found")
    void shouldReturnUserById() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserById("u1");

        assertTrue(result.isPresent());
        assertEquals("anna@gmail.com", result.get().getEmail());
        verify(userRepository, times(1)).findById("u1");
    }

    @Test
    @DisplayName("Should return user by username")
    void shouldReturnUserByUsername() {
        when(userRepository.findByUsername("anna")).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserByUsername("anna");

        assertTrue(result.isPresent());
        assertEquals("Anna", result.get().getName());
        verify(userRepository, times(1)).findByUsername("anna");
    }

    @Test
    @DisplayName("Should return user by email")
    void shouldReturnUserByEmail() {
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(sampleUser));

        Optional<User> result = userService.getUserByEmail("anna@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("anna", result.get().getUsername());
        verify(userRepository, times(1)).findByEmail("anna@gmail.com");
    }

    @Test
    @DisplayName("Should return users by role")
    void shouldReturnUsersByRole() {
        when(userRepository.findByRolesContaining(Role.ROLE_CLIENT)).thenReturn(List.of(sampleUser));

        List<User> clients = userService.getUsersByRole(Role.ROLE_CLIENT);

        assertEquals(1, clients.size());
        verify(userRepository, times(1)).findByRolesContaining(Role.ROLE_CLIENT);
    }

    @Test
    @DisplayName("Should create user with default ROLE_CLIENT if roles empty")
    void shouldCreateUserWithDefaultRole() {
        User newUser = new User("bob", "bob@gmail.com", "pass", "Bob");
        newUser.setRoles(new HashSet<>());

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.createUser(newUser);

        assertNotNull(created);
        assertNull(created.getId());
        assertTrue(created.getRoles().contains(Role.ROLE_CLIENT));
        verify(userRepository, times(1)).save(newUser);
    }

    @Test
    @DisplayName("Should update user details when found")
    void shouldUpdateUserWhenFound() {
        User updateDetails = new User();
        updateDetails.setName("Anna Updated");
        updateDetails.setEmail("newemail@gmail.com");

        when(userRepository.findById("u1")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<User> updated = userService.updateUser("u1", updateDetails);

        assertTrue(updated.isPresent());
        assertEquals("Anna Updated", updated.get().getName());
        assertEquals("newemail@gmail.com", updated.get().getEmail());
        verify(userRepository, times(1)).save(sampleUser);
    }

    @Test
    @DisplayName("Should add points to user")
    void shouldAddPointsToUser() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<User> updated = userService.addPointsToUser("u1", 25);

        assertTrue(updated.isPresent());
        assertEquals(75, updated.get().getPoints());
        verify(userRepository, times(1)).save(sampleUser);
    }

    @Test
    @DisplayName("Should delete user when exists")
    void shouldDeleteUserWhenExists() {
        when(userRepository.existsById("u1")).thenReturn(true);
        doNothing().when(userRepository).deleteById("u1");

        boolean deleted = userService.deleteUser("u1");

        assertTrue(deleted);
        verify(userRepository, times(1)).deleteById("u1");
    }

    @Test
    @DisplayName("Should return false when deleting non-existent user")
    void shouldReturnFalseWhenDeletingNonExistentUser() {
        when(userRepository.existsById("unknown")).thenReturn(false);

        boolean deleted = userService.deleteUser("unknown");

        assertFalse(deleted);
        verify(userRepository, never()).deleteById("unknown");
    }
}
