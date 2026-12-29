package soas.cryptowallet.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import soas.cryptowallet.model.CryptoWalletModel;

public interface CryptoWalletRepository extends JpaRepository<CryptoWalletModel, Long> {

	Optional<CryptoWalletModel> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);
}
