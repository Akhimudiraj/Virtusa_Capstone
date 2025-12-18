package com.example.demo.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;
	    
	    @Column(name = "username", nullable = false, length = 50)
	    private String username;
	    
	    @Column(nullable = false, length = 100)
	    private String action;
	    
	    @Column(name = "entity_type", nullable = false, length = 50)
	    private String entityType;
	    
	    @Column(name = "entity_id")
	    private Long entityId;
	    
	    @Column(name = "old_value", columnDefinition = "JSON")
	    private String oldValue;
	    
	    @Column(name = "new_value", columnDefinition = "JSON")
	    private String newValue;
	    
	    @Column(columnDefinition = "TEXT")
	    private String details;
	    
	    @Column(name = "ip_address", length = 45)
	    private String ipAddress;
	    
	    @Column(name = "user_agent", columnDefinition = "TEXT")
	    private String userAgent;
	    
	    @Column(name = "created_at")
	    private LocalDateTime createdAt;
	    
	    @PrePersist
	    protected void onCreate() {
	        createdAt = LocalDateTime.now();
	    }

}
