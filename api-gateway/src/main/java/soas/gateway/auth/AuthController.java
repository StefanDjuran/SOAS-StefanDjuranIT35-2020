package soas.gateway.auth;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class AuthController {
	@GetMapping("/auth/me")
	public Mono<Map<String, String>> me(Mono<Authentication> authentication) {
		return authentication.map(auth -> Map.of(
				"email", auth.getName(),
				"role", auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "")));
	}
}
