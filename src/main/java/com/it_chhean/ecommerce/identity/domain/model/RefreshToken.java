package com.it_chhean.ecommerce.identity.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public class RefreshToken {

    private final Long id;
    private final Long userId;
    private final String tokenHash;
    private final Instant createdAt;
    private final Instant expiryAt;
    private boolean revoked;

    private RefreshToken(Long id, Long userId, String tokenHash,
                         Instant createdAt, Instant expiryAt, boolean revoked) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.expiryAt = Objects.requireNonNull(expiryAt, "expiryAt cannot be null");
        this.revoked = revoked;
    }

    public static RefreshToken issue(Long userId, String tokenHash, Instant now, Duration ttl) {
        Objects.requireNonNull(now, "now cannot be null");
        Objects.requireNonNull(ttl, "ttl cannot be null");
        return new RefreshToken(null, userId, tokenHash, now, now.plus(ttl), false);
    }

    public static RefreshToken reconstitute(Long id, Long userId, String tokenHash,
                                            Instant createdAt, Instant expiryAt, boolean revoked) {
        Objects.requireNonNull(id, "id cannot be null during reconstitute");
        return new RefreshToken(id, userId, tokenHash, createdAt, expiryAt, revoked);
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiryAt);
    }

    public boolean isActive(Instant now) {
        return !revoked && !isExpired(now);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getTokenHash() { return tokenHash; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiryAt() { return expiryAt; }
    public boolean isRevoked() { return revoked; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RefreshToken other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
