package soas.library.services;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.MessageDto;
import soas.library.dto.UserAuthDto;
import soas.library.dto.UserDto;
import soas.library.util.AppHeaders;

public interface UsersService {
	@GetMapping("/users")
	List<UserDto> getAllUsers(@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/users/{id}")
	UserDto getUserById(@PathVariable("id") Long id,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PostMapping("/users")
	ResponseEntity<UserDto> createUser(@RequestBody UserDto user,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@PutMapping("/users/{id}")
	UserDto updateUser(@PathVariable("id") Long id, @RequestBody UserDto user,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@DeleteMapping("/users/{id}")
	MessageDto deleteUser(@PathVariable("id") Long id,
			@RequestHeader(value = AppHeaders.USER_ROLE, required = false) String requesterRole);

	@GetMapping("/users/internal/by-email")
	UserDto getUserByEmail(@RequestParam("email") String email);

	@GetMapping("/users/internal/auth")
	UserAuthDto getAuthData(@RequestParam("email") String email);
}
