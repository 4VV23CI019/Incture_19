package com.erasm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // BCrypt-hashed. Never logged, never returned in DTOs.
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;

    // EAGER: Role is a tiny lookup table and we always need it right after fetching
    // the User (e.g. to build the JWT) - lazy-loading it here caused LazyInitializationException
    // once the Hibernate session closed outside a @Transactional boundary.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    // One-To-One: User <-> Employee
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Employee employee;
}
