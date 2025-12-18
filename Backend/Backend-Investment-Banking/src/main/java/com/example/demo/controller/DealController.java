package com.example.demo.controller;


import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.CreateDealRequest;
import com.example.demo.dto.DealDto;
import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.PipelineSummaryDto;
import com.example.demo.dto.UpdateDealRequest;
import com.example.demo.entity.Deal;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;
import com.example.demo.service.DealService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/deals")
@RequiredArgsConstructor
public class DealController {
	
	   private final DealService dealService;
	    private final AuthService authService;
	    
	    @GetMapping
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<Page<DealDto>> getAllDeals(
	            @RequestParam(defaultValue = "0") int page,
	            @RequestParam(defaultValue = "10") int size,
	            @RequestParam(defaultValue = "updatedAt") String sortBy,
	            @RequestParam(defaultValue = "desc") String direction) {
	        
	        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc") ? 
	                Sort.Direction.ASC : Sort.Direction.DESC;
	        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
	        
	        Page<DealDto> deals = dealService.getAllDeals(pageable);
	        return ResponseEntity.ok(deals);
	    }
	    
	    @GetMapping("/{id}")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<DealDto> getDealById(@PathVariable Long id) {
	        DealDto deal = dealService.getDealById(id);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @PostMapping
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<DealDto> createDeal(@Valid @RequestBody CreateDealRequest request) {
	        User currentUser = authService.getCurrentUser();
	        DealDto deal = dealService.createDeal(request, currentUser);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @PutMapping("/{id}")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<DealDto> updateDeal(
	            @PathVariable Long id,
	            @Valid @RequestBody UpdateDealRequest request) {
	        User currentUser = authService.getCurrentUser();
	        DealDto deal = dealService.updateDeal(id, request, currentUser);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @PatchMapping("/{id}/stage")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<DealDto> updateDealStage(
	            @PathVariable Long id,
	            @RequestBody UpdateStageRequest request) {
	        User currentUser = authService.getCurrentUser();
	        DealDto deal = dealService.updateDealStage(id, request.getStage(), currentUser);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @PatchMapping("/{id}/value")
	    @PreAuthorize("hasRole('ADMIN')")
	    public ResponseEntity<DealDto> updateDealValue(
	            @PathVariable Long id,
	            @RequestBody UpdateValueRequest request) {
	        User currentUser = authService.getCurrentUser();
	        DealDto deal = dealService.updateDealValue(id, request.getValue(), currentUser);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @PostMapping("/{id}/notes")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<DealDto> addNote(
	            @PathVariable Long id,
	            @Valid @RequestBody NoteRequest request) {
	        User currentUser = authService.getCurrentUser();
	        DealDto deal = dealService.addNote(id, request, currentUser);
	        return ResponseEntity.ok(deal);
	    }
	    
	    @DeleteMapping("/{id}")
	    @PreAuthorize("hasRole('ADMIN')")
	    public ResponseEntity<Void> deleteDeal(@PathVariable Long id) {
	        User currentUser = authService.getCurrentUser();
	        dealService.deleteDeal(id, currentUser);
	        return ResponseEntity.noContent().build();
	    }
	    
	    @GetMapping("/pipeline/summary")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<List<PipelineSummaryDto>> getPipelineSummary() {
	        List<PipelineSummaryDto> summary = dealService.getPipelineSummary();
	        return ResponseEntity.ok(summary);
	    }
	    
	    @GetMapping("/search")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<List<DealDto>> searchDeals(@RequestParam String keyword) {
	        List<DealDto> deals = dealService.searchDeals(keyword);
	        return ResponseEntity.ok(deals);
	    }
	    
	    @GetMapping("/upcoming")
	    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
	    public ResponseEntity<List<DealDto>> getUpcomingDeals() {
	        List<DealDto> deals = dealService.getUpcomingDeals();
	        return ResponseEntity.ok(deals);
	    }
	    
	    // Inner classes for request DTOs
	    @Data
	    public static class UpdateStageRequest {
	        private Deal.DealStage stage;
	    }
	    
	    @Data
	    public static class UpdateValueRequest {
	        private BigDecimal value;
	    }

}
