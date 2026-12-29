package soas.users.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import soas.users.model.UserModel;

public interface UserRepository extends JpaRepository<UserModel, Long> {

	Optional<UserModel> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByRole(String role);
}
