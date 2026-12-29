package soas.gateway.auth;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
import soas.library.util.AppHeaders;

@Component
public class UserContextFilter implements GlobalFilter, Ordered {
	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerWebExchange cleaned = exchange.mutate()
				.request(r -> r.headers(h -> {
					h.remove(AppHeaders.USER_EMAIL);
					h.remove(AppHeaders.USER_ROLE);
				}))
				.build();

		return cleaned.getPrincipal()
				.filter(p -> p instanceof Authentication a && a.isAuthenticated()
						&& !(a instanceof AnonymousAuthenticationToken))
				.map(p -> {
					Authentication auth = (Authentication) p;
					String role = auth.getAuthorities().stream()
							.map(GrantedAuthority::getAuthority)
							.filter(a -> a.startsWith("ROLE_"))
							.map(a -> a.substring("ROLE_".length()))
							.findFirst().orElse("");
					return cleaned.mutate()
							.request(r -> r.header(AppHeaders.USER_EMAIL, auth.getName())
									.header(AppHeaders.USER_ROLE, role))
							.build();
				})
				.defaultIfEmpty(cleaned)
				.flatMap(chain::filter);
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}
}
