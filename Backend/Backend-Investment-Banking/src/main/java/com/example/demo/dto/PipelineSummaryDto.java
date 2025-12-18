package com.example.demo.dto;
import java.math.BigDecimal;

import lombok.Data;

@Data
public class PipelineSummaryDto {
	 private String stage;
	    private String stageDisplayName;
	    private Long dealCount;
	    private BigDecimal totalValue;
	    
	    public PipelineSummaryDto(String stage, Long dealCount, BigDecimal totalValue) {
	        this.stage = stage;
	        this.stageDisplayName = getDisplayName(stage);
	        this.dealCount = dealCount;
	        this.totalValue = totalValue;
	    }
	    
	    private String getDisplayName(String stage) {
	        switch (stage) {
	            case "PROSPECT": return "Prospect";
	            case "UNDER_EVALUATION": return "Under Evaluation";
	            case "TERM_SHEET_SUBMITTED": return "Term Sheet Submitted";
	            case "CLOSED": return "Closed";
	            case "LOST": return "Lost";
	            default: return stage;
	        }
	    }

}
