package com.example.demo.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import com.example.demo.entity.Deal;

@Data
public class DealDto {
	
	    private Long id;
	    private String dealId;
	    
	    @NotBlank(message = "Client name is required")
	    @Size(max = 200, message = "Client name cannot exceed 200 characters")
	    private String clientName;
	    
	    @NotNull(message = "Deal type is required")
	    private Deal.DealType dealType;
	    
	    @Size(max = 100, message = "Sector cannot exceed 100 characters")
	    private String sector;
	    
	    private String subSector;
	    private BigDecimal dealValue;
	    private String currency = "USD";
	    private Deal.DealStage currentStage = Deal.DealStage.PROSPECT;
	    private Integer probability = 0;
	    
	    @NotBlank(message = "Summary is required")
	    @Size(max = 1000, message = "Summary cannot exceed 1000 characters")
	    private String summary;
	    
	    private LocalDate expectedCloseDate;
	    private Long createdById;
	    private String createdByName;
	    private Long assignedToId;
	    private String assignedToName;
	    private Set<String> tags;
	    private Set<Long> teamMemberIds;
	    private Integer notesCount;
	    private Integer contactsCount;
	    private String createdAt;
	    private String updatedAt;

}
