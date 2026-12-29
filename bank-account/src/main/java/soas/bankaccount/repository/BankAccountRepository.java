package soas.bankaccount.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import soas.bankaccount.model.BankAccountModel;

public interface BankAccountRepository extends JpaRepository<BankAccountModel, Long> {

	Optional<BankAccountModel> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);
}
