package pl.beerclub.beer_club.dto;

import pl.beerclub.beer_club.model.Role;

import java.util.Set;

public record UserImportDto(String username, String email, String name, int points,
                            Set<Role> roles, String password) {
}
