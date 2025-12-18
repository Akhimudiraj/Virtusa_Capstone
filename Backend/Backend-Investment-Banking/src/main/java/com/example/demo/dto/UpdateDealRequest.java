package com.example.demo.dto;



import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import com.example.demo.entity.Deal;



@Data
public class UpdateDealRequest {
    @Size(max = 200, message = "Client name cannot exceed 200 characters")
    private String clientName;
    
    private Deal.DealType dealType;
    
    @Size(max = 100, message = "Sector cannot exceed 100 characters")
    private String sector;
    
    private String subSector;
    private BigDecimal dealValue;
    private String currency;
    private Integer probability;
    
    @Size(max = 1000, message = "Summary cannot exceed 1000 characters")
    private String summary;
    
    private LocalDate expectedCloseDate;
    private Long assignedToId;
    private Set<String> tags;
    private Set<Long> teamMemberIds;

}
