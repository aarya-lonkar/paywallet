
package com.aarya.paywallet.repository;

import com.aarya.paywallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByPhone(String phone);
    boolean existsByPhone(String phone);
}
