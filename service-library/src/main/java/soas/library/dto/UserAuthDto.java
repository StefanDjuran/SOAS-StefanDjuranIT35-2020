package soas.library.dto;

public record UserAuthDto(String email, String passwordHash, String role) {
}
