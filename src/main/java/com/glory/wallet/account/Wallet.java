package com.glory.wallet.account;

import com.glory.wallet.account.enums.WalletStatus;
import com.glory.wallet.account.enums.WalletType;
import com.glory.wallet.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "wallets")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "account_number", nullable = false, unique = true, length = 10)
    private String accountNumber;

    @Column(nullable = false)
    @Builder.Default
    private long balance = 0L;

    @Column(nullable = false)
    @Builder.Default
    private short tier = 1;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private WalletType type;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private WalletStatus status;

    @Column(nullable = false, name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(nullable = false, name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
