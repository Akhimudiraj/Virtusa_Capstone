package com.example.demo.dto;

import com.example.demo.entity.DealNote;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoteRequest {
	
    @NotBlank(message = "Note content is required")
    private String content;
    
    private DealNote.NoteType noteType = DealNote.NoteType.INTERNAL;
    private Boolean isPrivate = false;

}
