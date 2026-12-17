package com.it_chhean.ecommerce.identity.infrastructure.persistence.jpa;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import com.it_chhean.ecommerce.identity.domain.model.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 250)
    private String username;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private UserStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id")
    private UserProfileJpaEntity profile;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<RoleJpaEntity> roles = new HashSet<>();

    protected UserJpaEntity() {}
    
    public static UserJpaEntity fromDomain(com.it_chhean.ecommerce.identity.domain.model.User domainUser) {

        if (domainUser == null) return null;

        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(domainUser.getId());
        entity.username = domainUser.getUsername();
        entity.email = domainUser.getEmail();
        entity.passwordHash = domainUser.getPasswordHash();
        entity.status = domainUser.getStatus();
        entity.createdAt = domainUser.getCreatedAt();

        entity.profile = domainUser.getProfile() != null 
            ? UserProfileJpaEntity.fromDomain(domainUser.getProfile()) : null;

        if (domainUser.getRoles() != null) {
            entity.roles = domainUser.getRoles().stream()
                .map(RoleJpaEntity::fromDomain)
                .collect(Collectors.toSet());
        }

        return entity;
    }

    public com.it_chhean.ecommerce.identity.domain.model.User toDomain() {

        Set<com.it_chhean.ecommerce.identity.domain.model.Role> domainRoles = this.roles.stream()
                .map(RoleJpaEntity::toDomain)
                .collect(Collectors.toSet());

        com.it_chhean.ecommerce.identity.domain.model.UserProfile domainProfile =
                this.profile != null ? this.profile.toDomain() : null;

        return com.it_chhean.ecommerce.identity.domain.model.User.reconstitute(
                this.id,
                this.username,
                this.email,
                this.passwordHash,
                domainProfile,
                this.status,
                this.createdAt,
                domainRoles
        );
    }

}
