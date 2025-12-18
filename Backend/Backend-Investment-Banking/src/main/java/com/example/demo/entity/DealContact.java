package com.example.demo.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "deal_contacts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealContact {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "deal_id", nullable = false)
	    private Deal deal;
	    
	    @Column(nullable = false, length = 100)
	    private String name;
	    
	    @Column(length = 100)
	    private String title;
	    
	    @Column(length = 100)
	    private String email;
	    
	    @Column(length = 20)
	    private String phone;
	    
	    @Column(name = "is_primary")
	    private Boolean isPrimary = false;
	    
	    @Column(name = "created_at")
	    private LocalDateTime createdAt;
	    
	    @Column(name = "updated_at")
	    private LocalDateTime updatedAt;
	    
	    @PrePersist
	    protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
}
