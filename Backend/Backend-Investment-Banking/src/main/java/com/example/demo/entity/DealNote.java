package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "deal_notes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealNote {
	
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "deal_id", nullable = false)
	    private Deal deal;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;
	    
	    @Enumerated(EnumType.STRING)
	    @Column(name = "note_type", length = 30)
	    private NoteType noteType = NoteType.INTERNAL;
	    
	    @Column(columnDefinition = "TEXT", nullable = false)
	    private String content;
	    
	    @Column(name = "is_private")
	    private Boolean isPrivate = false;
	    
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
	    
	    public enum NoteType {
	        INTERNAL, CLIENT_COMMUNICATION, MEETING_SUMMARY, FOLLOW_UP
	    }

}
