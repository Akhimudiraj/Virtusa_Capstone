package com.example.demo.entity;



import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "deal_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealDocument {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "deal_id", nullable = false)
	    private Deal deal;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;
	    
	    @Column(name = "file_name", nullable = false, length = 255)
	    private String fileName;
	    
	    @Column(name = "file_path", nullable = false, length = 500)
	    private String filePath;
	    
	    @Column(name = "file_type", length = 50)
	    private String fileType;
	    
	    @Column(name = "file_size")
	    private Long fileSize;
	    
	    @Column(columnDefinition = "TEXT")
	    private String description;
	    
	    @Column(name = "uploaded_at")
	    private LocalDateTime uploadedAt;
	    
	    @PrePersist
	    protected void onCreate() {
	        uploadedAt = LocalDateTime.now();
	    }

}
