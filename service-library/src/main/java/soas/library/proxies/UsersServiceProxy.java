package soas.library.proxies;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import soas.library.dto.UserDto;

@FeignClient(name = "users-service")
public interface UsersServiceProxy {
	@GetMapping("/users/internal/by-email")
	UserDto getUserByEmail(@RequestParam("email") String email);
}
