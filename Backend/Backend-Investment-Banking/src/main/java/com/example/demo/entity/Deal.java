package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;



import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "deals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deal {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(name = "deal_id", unique = true, nullable = false, length = 50)
	    private String dealId;
	    
	    @Column(name = "client_name", nullable = false, length = 200)
	    private String clientName;
	    
	    @Enumerated(EnumType.STRING)
	    @Column(name = "deal_type", nullable = false, length = 50)
	    private DealType dealType;
	    
	    @Column(length = 100)
	    private String sector;
	    
	    @Column(name = "sub_sector", length = 100)
	    private String subSector;
	    
	    @Column(name = "deal_value", precision = 15, scale = 2)
	    private BigDecimal dealValue = BigDecimal.ZERO;
	    
	    @Column(length = 3)
	    private String currency = "USD";
	    
	    @Enumerated(EnumType.STRING)
	    @Column(name = "current_stage", length = 50)
	    private DealStage currentStage = DealStage.PROSPECT;
	    
	    @Column(columnDefinition = "TINYINT")
	    private Integer probability = 0;
	    
	    @Column(columnDefinition = "TEXT")
	    private String summary;
	    
	    @Column(name = "expected_close_date")
	    private LocalDate expectedCloseDate;
	    
	    @Column(name = "is_archived")
	    private Boolean isArchived = false;
	    
	    @Column(name = "created_at")
	    private LocalDateTime createdAt;
	    
	    @Column(name = "updated_at")
	    private LocalDateTime updatedAt;
	    
	    // Relationships
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "created_by", nullable = false)
	    private User createdBy;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "assigned_to")
	    private User assignedTo;
	    
	    @OneToMany(mappedBy = "deal", cascade = CascadeType.ALL, orphanRemoval = true)
	    private Set<DealNote> notes = new HashSet<>();
	    
	    @OneToMany(mappedBy = "deal", cascade = CascadeType.ALL, orphanRemoval = true)
	    private Set<DealContact> contacts = new HashSet<>();
	    
	    @OneToMany(mappedBy = "deal", cascade = CascadeType.ALL, orphanRemoval = true)
	    private Set<DealDocument> documents = new HashSet<>();
	    
	    @ManyToMany
	    @JoinTable(
	        name = "deal_team_members",
	        joinColumns = @JoinColumn(name = "deal_id"),
	        inverseJoinColumns = @JoinColumn(name = "user_id")
	    )
	    private Set<User> teamMembers = new HashSet<>();
	    
	    @ElementCollection
	    @CollectionTable(name = "deal_tags", joinColumns = @JoinColumn(name = "deal_id"))
	    @Column(name = "tag")
	    private Set<String> tags = new HashSet<>();
	    
	    @PrePersist
	    protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	        if (dealId == null) {
	            dealId = "DEAL-" + System.currentTimeMillis();
	        }
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
	    
	    public enum DealType {
	        M_AND_A("M&A"),
	        EQUITY_FINANCING("Equity Financing"),
	        DEBT_OFFERING("Debt Offering"),
	        IPO_MANDATE("IPO Mandate");
	        
	        private final String displayName;
	        
	        DealType(String displayName) {
	            this.displayName = displayName;
	        }
	        
	        public String getDisplayName() {
	            return displayName;
	        }
	    }
	    
	    public enum DealStage {
	        PROSPECT("Prospect"),
	        UNDER_EVALUATION("Under Evaluation"),
	        TERM_SHEET_SUBMITTED("Term Sheet Submitted"),
	        CLOSED("Closed"),
	        LOST("Lost");
	        
	        private final String displayName;
	        
	        DealStage(String displayName) {
	            this.displayName = displayName;
	        }
	        
	        public String getDisplayName() {
	            return displayName;
	        }
	    }

}
