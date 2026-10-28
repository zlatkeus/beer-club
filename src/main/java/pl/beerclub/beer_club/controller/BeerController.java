package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.service.BeerService;

import java.util.List;

@RestController
@Tag(name = "Beer Catalog", description = "Endpoints for managing and viewing beers")
public class BeerController {
    private final BeerService beerService;

    public BeerController(BeerService beerService) {
        this.beerService = beerService;
    }

    @Operation(summary = "Get list of beers", description = "Retrieve all beers or filter by availability")
    @GetMapping("/api/beers")
    public List<Beer> getBeers(@RequestParam(required = false, defaultValue = "false") boolean availableOnly) {
        if (availableOnly) {
            return beerService.getAvailableBeers();
        }
        return beerService.getAllBeers();
    }

    @Operation(summary = "Get beer by ID", description = "Retrieve details of a specific beer by its ID")
    @GetMapping("/api/beers/{id}")
    public ResponseEntity<Beer> getBeerById(@PathVariable String id) {
        return beerService.getBeerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create beer", description = "Add a new beer to the catalog (Admin)")
    @PostMapping({"/api/beers", "/api/admin/beers"})
    public ResponseEntity<Beer> createBeer(@RequestBody Beer beer) {
        Beer createdBeer = beerService.createBeer(beer);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBeer);
    }

    @Operation(summary = "Update beer", description = "Update an existing beer in the catalog (Admin)")
    @PutMapping({"/api/beers/{id}", "/api/admin/beers/{id}"})
    public ResponseEntity<Beer> updateBeer(@PathVariable String id, @RequestBody Beer beer) {
        return beerService.updateBeer(id, beer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete beer", description = "Remove a beer from the catalog by ID (Admin)")
    @DeleteMapping({"/api/beers/{id}", "/api/admin/beers/{id}"})
    public ResponseEntity<Void> deleteBeer(@PathVariable String id) {
        if (beerService.deleteBeer(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
