package soas.gateway.auth;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
import soas.library.dto.UserAuthDto;
import soas.library.util.Roles;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
	@Bean
	SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
		return http
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.formLogin(ServerHttpSecurity.FormLoginSpec::disable)
				.logout(ServerHttpSecurity.LogoutSpec::disable)
				.cors(cors -> cors.configurationSource(corsConfigurationSource()))
				.securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
				.httpBasic(basic -> basic
						.authenticationEntryPoint(this::unauthorized)
						.authenticationFailureHandler((webFilterExchange, ex) ->
								unauthorized(webFilterExchange.getExchange(), ex)))
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint(this::unauthorized)
						.accessDeniedHandler((exchange, denied) -> writeError(exchange, HttpStatus.FORBIDDEN,
								"Nemate pravo pristupa ovoj funkcionalnosti sa vasom ulogom")))
				.authorizeExchange(auth -> auth
						.pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.pathMatchers("/*/internal/**").denyAll()
						.pathMatchers("/actuator/health").permitAll()

						.pathMatchers("/currency-exchange/**", "/crypto-exchange/**").permitAll()

						.pathMatchers("/auth/me").authenticated()

						.pathMatchers("/currency-conversion/**", "/trade-service/**").hasRole(Roles.USER)

						.pathMatchers(HttpMethod.DELETE, "/users/**").hasRole(Roles.OWNER)
						.pathMatchers("/users/**").hasAnyRole(Roles.OWNER, Roles.ADMIN)

						.pathMatchers(HttpMethod.GET, "/bank-account/**", "/crypto-wallet/**")
						.hasAnyRole(Roles.ADMIN, Roles.USER)
						.pathMatchers(HttpMethod.POST, "/bank-account/**", "/crypto-wallet/**").hasRole(Roles.ADMIN)
						.pathMatchers(HttpMethod.PUT, "/bank-account/**", "/crypto-wallet/**").hasRole(Roles.ADMIN)
						.pathMatchers("/bank-account/**", "/crypto-wallet/**").denyAll()

						.anyExchange().authenticated())
				.build();
	}

	@Bean
	ReactiveUserDetailsService userDetailsService(WebClient.Builder webClientBuilder) {
		WebClient client = webClientBuilder.baseUrl("http://users-service").build();
		return email -> client.get()
				.uri(uri -> uri.path("/users/internal/auth").queryParam("email", email).build())
				.retrieve()
				.bodyToMono(UserAuthDto.class)
				.map(user -> User.withUsername(user.email())
						.password(user.passwordHash())
						.roles(user.role())
						.build())
				.onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.empty())
				.onErrorMap(e -> !(e instanceof AuthenticationServiceException),
						e -> new AuthenticationServiceException("users-service nije dostupan", e));
	}

	@Bean
	@LoadBalanced
	WebClient.Builder loadBalancedWebClientBuilder() {
		return WebClient.builder();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		config.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}

	private Mono<Void> unauthorized(ServerWebExchange exchange,
			org.springframework.security.core.AuthenticationException ex) {
		if (ex instanceof AuthenticationServiceException) {
			return writeError(exchange, HttpStatus.SERVICE_UNAVAILABLE,
					"Prijava trenutno nije moguca - users-service nije dostupan");
		}
		if (!"XMLHttpRequest".equals(exchange.getRequest().getHeaders().getFirst("X-Requested-With"))) {
			exchange.getResponse().getHeaders().set("WWW-Authenticate", "Basic realm=\"SOAS\"");
		}
		String message = exchange.getRequest().getHeaders().containsKey("Authorization")
				? "Pogresan email ili lozinka"
				: "Potrebna je prijava (basic autentikacija: email i lozinka)";
		return writeError(exchange, HttpStatus.UNAUTHORIZED, message);
	}

	private Mono<Void> writeError(ServerWebExchange exchange, HttpStatus status, String message) {
		var response = exchange.getResponse();
		response.setStatusCode(status);
		response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
		String json = "{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status.value()
				+ ",\"error\":\"" + status.getReasonPhrase() + "\",\"message\":\"" + message.replace("\"", "'")
				+ "\",\"path\":\"" + exchange.getRequest().getPath().value() + "\"}";
		DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
		return response.writeWith(Mono.just(buffer));
	}
}
