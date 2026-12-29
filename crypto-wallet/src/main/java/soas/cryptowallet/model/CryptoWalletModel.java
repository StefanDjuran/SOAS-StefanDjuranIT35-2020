package soas.cryptowallet.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "crypto_wallets")
public class CryptoWalletModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String email;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "crypto_wallet_balances", joinColumns = @JoinColumn(name = "wallet_id"))
	@MapKeyColumn(name = "currency", length = 10)
	@Column(name = "amount", precision = 19, scale = 8, nullable = false)
	private Map<String, BigDecimal> balances = new HashMap<>();

	public CryptoWalletModel() {
	}

	public CryptoWalletModel(String email) {
		this.email = email;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Map<String, BigDecimal> getBalances() {
		return balances;
	}

	public void setBalances(Map<String, BigDecimal> balances) {
		this.balances = balances;
	}
}
