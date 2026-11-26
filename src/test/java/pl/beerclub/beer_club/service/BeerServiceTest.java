package pl.beerclub.beer_club.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.repository.BeerRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeerServiceTest {

    @Mock
    private BeerRepository beerRepository;

    @InjectMocks
    private BeerService beerService;

    private Beer sampleBeer;

    @BeforeEach
    void setUp() {
        sampleBeer = new Beer("b1", "Pilsner Urquell", "Czech lager", 14.50, "Pilsner", 4.4, 500, true);
    }

    @Test
    @DisplayName("Should return all beers")
    void shouldReturnAllBeers() {
        when(beerRepository.findAll()).thenReturn(List.of(sampleBeer));

        List<Beer> beers = beerService.getAllBeers();

        assertEquals(1, beers.size());
        assertEquals("Pilsner Urquell", beers.get(0).getName());
        verify(beerRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return available beers")
    void shouldReturnAvailableBeers() {
        when(beerRepository.findByAvailable(true)).thenReturn(List.of(sampleBeer));

        List<Beer> beers = beerService.getAvailableBeers();

        assertEquals(1, beers.size());
        assertTrue(beers.get(0).isAvailable());
        verify(beerRepository, times(1)).findByAvailable(true);
    }

    @Test
    @DisplayName("Should return beer by ID when found")
    void shouldReturnBeerByIdWhenFound() {
        when(beerRepository.findById("b1")).thenReturn(Optional.of(sampleBeer));

        Optional<Beer> result = beerService.getBeerById("b1");

        assertTrue(result.isPresent());
        assertEquals("Pilsner Urquell", result.get().getName());
        verify(beerRepository, times(1)).findById("b1");
    }

    @Test
    @DisplayName("Should return empty optional when beer not found by ID")
    void shouldReturnEmptyWhenBeerNotFound() {
        when(beerRepository.findById("unknown")).thenReturn(Optional.empty());

        Optional<Beer> result = beerService.getBeerById("unknown");

        assertTrue(result.isEmpty());
        verify(beerRepository, times(1)).findById("unknown");
    }

    @Test
    @DisplayName("Should create beer with null id")
    void shouldCreateBeer() {
        Beer newBeer = new Beer("Guinness", "Stout", 18.00, "Stout", 4.2, 500, true);
        Beer savedBeer = new Beer("b2", "Guinness", "Stout", 18.00, "Stout", 4.2, 500, true);

        when(beerRepository.save(any(Beer.class))).thenReturn(savedBeer);

        Beer created = beerService.createBeer(newBeer);

        assertNotNull(created);
        assertEquals("b2", created.getId());
        assertEquals("Guinness", created.getName());
        verify(beerRepository, times(1)).save(newBeer);
    }

    @Test
    @DisplayName("Should import a beer with a new ID")
    void shouldImportBeerAndIgnoreOldId() {
        Beer importedBeer = new Beer("old-id", "Imported Pilsner", "Imported", 12.0, "Pilsner", 4.5, 500, true);
        when(beerRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<Beer> result = beerService.importBeers(List.of(importedBeer));

        assertEquals(1, result.size());
        assertNull(importedBeer.getId());
        verify(beerRepository).saveAll(List.of(importedBeer));
    }

    @Test
    @DisplayName("Should reject invalid beer import before saving any beers")
    void shouldRejectInvalidBeerImport() {
        Beer validBeer = new Beer("Good beer", "Valid", 10.0, "Lager", 5.0, 500, true);
        Beer invalidBeer = new Beer("", "Invalid", -1.0, "", 5.0, 500, true);

        assertThrows(IllegalArgumentException.class, () -> beerService.importBeers(List.of(validBeer, invalidBeer)));
        verify(beerRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("Should update beer when it exists")
    void shouldUpdateBeerWhenExists() {
        Beer updateDetails = new Beer(null, "Updated Name", "Updated Desc", 20.00, "IPA", 6.0, 330, false);

        when(beerRepository.findById("b1")).thenReturn(Optional.of(sampleBeer));
        when(beerRepository.save(any(Beer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Beer> updated = beerService.updateBeer("b1", updateDetails);

        assertTrue(updated.isPresent());
        assertEquals("Updated Name", updated.get().getName());
        assertEquals(20.00, updated.get().getPrice());
        assertEquals("IPA", updated.get().getType());
        assertFalse(updated.get().isAvailable());
        verify(beerRepository, times(1)).save(sampleBeer);
    }

    @Test
    @DisplayName("Should return empty when updating non-existent beer")
    void shouldReturnEmptyWhenUpdatingNonExistentBeer() {
        Beer updateDetails = new Beer(null, "Name", "Desc", 10.0, "Lager", 5.0, 500, true);
        when(beerRepository.findById("unknown")).thenReturn(Optional.empty());

        Optional<Beer> result = beerService.updateBeer("unknown", updateDetails);

        assertTrue(result.isEmpty());
        verify(beerRepository, never()).save(any(Beer.class));
    }

    @Test
    @DisplayName("Should delete beer when it exists")
    void shouldDeleteBeerWhenExists() {
        when(beerRepository.existsById("b1")).thenReturn(true);
        doNothing().when(beerRepository).deleteById("b1");

        boolean deleted = beerService.deleteBeer("b1");

        assertTrue(deleted);
        verify(beerRepository, times(1)).deleteById("b1");
    }

    @Test
    @DisplayName("Should return false when deleting non-existent beer")
    void shouldReturnFalseWhenDeletingNonExistentBeer() {
        when(beerRepository.existsById("unknown")).thenReturn(false);

        boolean deleted = beerService.deleteBeer("unknown");

        assertFalse(deleted);
        verify(beerRepository, never()).deleteById("unknown");
    }
}
