package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(unique = true, nullable = false, length = 50)
	    private String username;
	    
	    @Column(unique = true, nullable = false, length = 100)
	    private String email;
	    
	    @Column(name = "password_hash", nullable = false)
	    private String passwordHash;
	    
	    @Column(name = "first_name", length = 50)
	    private String firstName;
	    
	    @Column(name = "last_name", length = 50)
	    private String lastName;
	    
	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false, length = 20)
	    private Role role = Role.USER;
	    
	    @Column(name = "department", length = 100)
	    private String department;
	    
	    @Column(name = "is_active")
	    private Boolean isActive = true;
	    
	    @Column(name = "last_login")
	    private LocalDateTime lastLogin;
	    
	    @Column(name = "created_at")
	    private LocalDateTime createdAt;
	    
	    @Column(name = "updated_at")
	    private LocalDateTime updatedAt;
	    
	    // Relationships
	    @OneToMany(mappedBy = "createdBy")
	    private Set<Deal> createdDeals = new HashSet<>();
	    
	    @OneToMany(mappedBy = "assignedTo")
	    private Set<Deal> assignedDeals = new HashSet<>();
	    
	    @OneToMany(mappedBy = "user")
	    private Set<DealNote> notes = new HashSet<>();
	    
	    @ManyToMany(mappedBy = "teamMembers")
	    private Set<Deal> teamDeals = new HashSet<>();
	    
	    @PrePersist
	    protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
	    
	    public enum Role {
	        USER, ADMIN
	    }

}
