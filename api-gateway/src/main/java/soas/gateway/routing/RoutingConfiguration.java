package soas.gateway.routing;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutingConfiguration {
	@Bean
	RouteLocator routes(RouteLocatorBuilder builder) {
		return builder.routes()
				.route("currency-exchange", r -> r.path("/currency-exchange", "/currency-exchange/**")
						.uri("lb://currency-exchange"))
				.route("crypto-exchange", r -> r.path("/crypto-exchange", "/crypto-exchange/**")
						.uri("lb://crypto-exchange"))
				.route("currency-conversion", r -> r.path("/currency-conversion", "/currency-conversion/**")
						.uri("lb://currency-conversion"))
				.route("trade-service", r -> r.path("/trade-service", "/trade-service/**")
						.uri("lb://trade-service"))
				.route("users-service", r -> r.path("/users", "/users/**")
						.uri("lb://users-service"))
				.route("bank-account", r -> r.path("/bank-account", "/bank-account/**")
						.uri("lb://bank-account"))
				.route("crypto-wallet", r -> r.path("/crypto-wallet", "/crypto-wallet/**")
						.uri("lb://crypto-wallet"))
				.build();
	}
}
