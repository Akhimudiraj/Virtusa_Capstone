package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CreateDealRequest;
import com.example.demo.dto.DealDto;
import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.PipelineSummaryDto;
import com.example.demo.dto.UpdateDealRequest;
import com.example.demo.entity.Deal;
import com.example.demo.entity.DealNote;
import com.example.demo.entity.User;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.repository.DealNoteRepository;
import com.example.demo.repository.DealRepository;
import com.example.demo.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DealService {
	
	 
    private final DealRepository dealRepository;
    private final DealNoteRepository dealNoteRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final AuditService auditService;
    
    @Transactional(readOnly = true)
    public Page<DealDto> getAllDeals(Pageable pageable) {
        return dealRepository.findByIsArchivedFalse(pageable)
                .map(this::convertToDto);
    }
    
    @Transactional(readOnly = true)
    public List<DealDto> getDealsByStage(Deal.DealStage stage) {
        return dealRepository.findByCurrentStage(stage).stream()
                .filter(deal -> !deal.getIsArchived())
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public DealDto getDealById(Long id) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        if (deal.getIsArchived()) {
            throw new ResourceNotFoundException("Deal is archived");
        }
        
        return convertToDto(deal);
    }
    
    @Transactional
    public DealDto createDeal(CreateDealRequest request, User createdBy) {
        Deal deal = new Deal();
        deal.setClientName(request.getClientName());
        deal.setDealType(request.getDealType());
        deal.setSector(request.getSector());
        deal.setSubSector(request.getSubSector());
        deal.setDealValue(request.getDealValue() != null ? request.getDealValue() : BigDecimal.ZERO);
        deal.setCurrency(request.getCurrency());
        deal.setProbability(request.getProbability() != null ? request.getProbability() : 0);
        deal.setSummary(request.getSummary());
        deal.setExpectedCloseDate(request.getExpectedCloseDate());
        deal.setCreatedBy(createdBy);
        deal.setTags(request.getTags());
        
        // Set assigned to
        if (request.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            deal.setAssignedTo(assignedTo);
        } else {
            deal.setAssignedTo(createdBy);
        }
        
        // Add team members
        if (request.getTeamMemberIds() != null && !request.getTeamMemberIds().isEmpty()) {
            Set<User> teamMembers = new HashSet<>(userRepository.findAllById(request.getTeamMemberIds()));
            deal.setTeamMembers(teamMembers);
        }
        
        Deal savedDeal = dealRepository.save(deal);
        
        // Audit log
        auditService.logAction(createdBy, "DEAL_CREATED", "Deal", 
                              savedDeal.getId(), "Created new deal: " + savedDeal.getClientName());
        
        return convertToDto(savedDeal);
    }
    
    @Transactional
    public DealDto updateDeal(Long id, UpdateDealRequest request, User updatedBy) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        if (deal.getIsArchived()) {
            throw new ResourceNotFoundException("Deal is archived");
        }
        
        // Check if user has permission (created by or admin)
        if (!updatedBy.getRole().equals(User.Role.ADMIN) && 
            !deal.getCreatedBy().getId().equals(updatedBy.getId())) {
            throw new AccessDeniedException("You don't have permission to update this deal");
        }
        
        // Update fields if provided
        if (request.getClientName() != null) {
            deal.setClientName(request.getClientName());
        }
        if (request.getDealType() != null) {
            deal.setDealType(request.getDealType());
        }
        if (request.getSector() != null) {
            deal.setSector(request.getSector());
        }
        if (request.getSubSector() != null) {
            deal.setSubSector(request.getSubSector());
        }
        if (request.getCurrency() != null) {
            deal.setCurrency(request.getCurrency());
        }
        if (request.getProbability() != null) {
            deal.setProbability(request.getProbability());
        }
        if (request.getSummary() != null) {
            deal.setSummary(request.getSummary());
        }
        if (request.getExpectedCloseDate() != null) {
            deal.setExpectedCloseDate(request.getExpectedCloseDate());
        }
        if (request.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            deal.setAssignedTo(assignedTo);
        }
        if (request.getTags() != null) {
            deal.setTags(request.getTags());
        }
        if (request.getTeamMemberIds() != null) {
            Set<User> teamMembers = new HashSet<>(userRepository.findAllById(request.getTeamMemberIds()));
            deal.setTeamMembers(teamMembers);
        }
        
        Deal updatedDeal = dealRepository.save(deal);
        
        auditService.logAction(updatedBy, "DEAL_UPDATED", "Deal", id, "Updated deal details");
        
        return convertToDto(updatedDeal);
    }
    
    @Transactional
    public DealDto updateDealStage(Long id, Deal.DealStage stage, User updatedBy) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        if (deal.getIsArchived()) {
            throw new ResourceNotFoundException("Deal is archived");
        }
        
        Deal.DealStage oldStage = deal.getCurrentStage();
        deal.setCurrentStage(stage);
        
        Deal updatedDeal = dealRepository.save(deal);
        
        // Add note about stage change
        DealNote note = new DealNote();
        note.setDeal(deal);
        note.setUser(updatedBy);
        note.setNoteType(DealNote.NoteType.INTERNAL);
        note.setContent("Stage changed from " + oldStage.getDisplayName() + " to " + stage.getDisplayName());
        dealNoteRepository.save(note);
        
        auditService.logAction(updatedBy, "DEAL_STAGE_UPDATED", "Deal", 
                              id, oldStage.name() + " → " + stage.name());
        
        return convertToDto(updatedDeal);
    }
    
    @Transactional
    public DealDto updateDealValue(Long id, BigDecimal value, User updatedBy) {
        if (!updatedBy.getRole().equals(User.Role.ADMIN)) {
            throw new AccessDeniedException("Only ADMIN can update deal value");
        }
        
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        if (deal.getIsArchived()) {
            throw new ResourceNotFoundException("Deal is archived");
        }
        
        BigDecimal oldValue = deal.getDealValue();
        deal.setDealValue(value);
        
        Deal updatedDeal = dealRepository.save(deal);
        
        auditService.logAction(updatedBy, "DEAL_VALUE_UPDATED", "Deal", 
                              id, oldValue + " → " + value);
        
        return convertToDto(updatedDeal);
    }
    
    @Transactional
    public DealDto addNote(Long dealId, NoteRequest request, User user) {
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + dealId));
        
        if (deal.getIsArchived()) {
            throw new ResourceNotFoundException("Deal is archived");
        }
        
        DealNote note = new DealNote();
        note.setDeal(deal);
        note.setUser(user);
        note.setNoteType(request.getNoteType());
        note.setContent(request.getContent());
        note.setIsPrivate(request.getIsPrivate());
        
        dealNoteRepository.save(note);
        
        auditService.logAction(user, "DEAL_NOTE_ADDED", "Deal", dealId, "Added note to deal");
        
        return convertToDto(deal);
    }
    
    @Transactional
    public void deleteDeal(Long id, User deletedBy) {
        if (!deletedBy.getRole().equals(User.Role.ADMIN)) {
            throw new AccessDeniedException("Only ADMIN can delete deals");
        }
        
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        dealRepository.delete(deal);
        
        auditService.logAction(deletedBy, "DEAL_DELETED", "Deal", id, "Deleted deal: " + deal.getClientName());
    }
    
    @Transactional
    public void archiveDeal(Long id, User user) {
        Deal deal = dealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deal not found with id: " + id));
        
        deal.setIsArchived(true);
        dealRepository.save(deal);
        
        auditService.logAction(user, "DEAL_ARCHIVED", "Deal", id, "Archived deal");
    }
    
    @Transactional(readOnly = true)
    public List<PipelineSummaryDto> getPipelineSummary() {
        List<Object[]> results = dealRepository.getPipelineSummary();
        return results.stream()
                .map(row -> new PipelineSummaryDto(
                        (String) row[0],
                        ((Long) row[1]),
                        (BigDecimal) row[2]
                ))
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<DealDto> searchDeals(String keyword) {
        return dealRepository.searchDeals(keyword).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<DealDto> getUpcomingDeals() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(1);
        return dealRepository.findUpcomingDeals(startDate, endDate).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private DealDto convertToDto(Deal deal) {
        DealDto dto = modelMapper.map(deal, DealDto.class);
        
        dto.setCreatedById(deal.getCreatedBy().getId());
        dto.setCreatedByName(deal.getCreatedBy().getFirstName() + " " + deal.getCreatedBy().getLastName());
        
        if (deal.getAssignedTo() != null) {
            dto.setAssignedToId(deal.getAssignedTo().getId());
            dto.setAssignedToName(deal.getAssignedTo().getFirstName() + " " + deal.getAssignedTo().getLastName());
        }
        
        // Set team member IDs
        Set<Long> teamMemberIds = deal.getTeamMembers().stream()
                .map(User::getId)
                .collect(Collectors.toSet());
        dto.setTeamMemberIds(teamMemberIds);
        
        // Count notes
        dto.setNotesCount(deal.getNotes().size());
        
        if (deal.getCreatedAt() != null) {
            dto.setCreatedAt(deal.getCreatedAt().toString());
        }
        if (deal.getUpdatedAt() != null) {
            dto.setUpdatedAt(deal.getUpdatedAt().toString());
        }
        
        return dto;
    }
	 
}
