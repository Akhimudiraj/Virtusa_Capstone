package com.example.demo.repository;



import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.entity.Deal;
import com.example.demo.entity.User;

@Repository
public interface DealRepository extends JpaRepository<Deal, Long> {
	
	  Optional<Deal> findByDealId(String dealId);
	    List<Deal> findByCreatedBy(User createdBy);
	    List<Deal> findByAssignedTo(User assignedTo);
	    List<Deal> findByCurrentStage(Deal.DealStage stage);
	    List<Deal> findByDealType(Deal.DealType type);
	    List<Deal> findBySector(String sector);
	    List<Deal> findByIsArchivedFalse();
	    Page<Deal> findByIsArchivedFalse(Pageable pageable);
	    
	    @Query("SELECT d FROM Deal d WHERE d.isArchived = false AND " +
	            "(LOWER(d.clientName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
	            "LOWER(d.dealId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
	            "LOWER(d.summary) LIKE LOWER(CONCAT('%', :keyword, '%')))")
	     List<Deal> searchDeals(@Param("keyword") String keyword);
	     
	     @Query("SELECT d FROM Deal d WHERE d.isArchived = false AND " +
	            "d.expectedCloseDate BETWEEN :startDate AND :endDate")
	     List<Deal> findUpcomingDeals(@Param("startDate") LocalDate startDate,
	                                 @Param("endDate") LocalDate endDate);
	     
	     @Query("SELECT d.currentStage as stage, COUNT(d) as count, SUM(d.dealValue) as totalValue " +
	            "FROM Deal d WHERE d.isArchived = false GROUP BY d.currentStage")
	     List<Object[]> getPipelineSummary();
	     
	     @Query("SELECT d FROM Deal d JOIN d.teamMembers tm WHERE tm.id = :userId AND d.isArchived = false")
	     List<Deal> findDealsByTeamMember(@Param("userId") Long userId);
	     
	     @Query("SELECT COUNT(d) FROM Deal d WHERE d.isArchived = false")
	     Long countActiveDeals();
	     
	     @Query("SELECT SUM(d.dealValue) FROM Deal d WHERE d.isArchived = false AND d.currentStage = 'CLOSED'")
	     BigDecimal getTotalClosedValue();
	     
	     @Query("SELECT d.sector, COUNT(d) as dealCount, SUM(d.dealValue) as totalValue " +
	            "FROM Deal d WHERE d.isArchived = false AND d.sector IS NOT NULL " +
	            "GROUP BY d.sector ORDER BY totalValue DESC")
	     List<Object[]> getSectorAnalysis();

}
