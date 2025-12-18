package com.example.demo.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.DealNote;

import java.util.List;

@Repository
public interface DealNoteRepository  extends JpaRepository<DealNote, Long> {
	   List<DealNote> findByDealId(Long dealId);
	    List<DealNote> findByDealIdAndIsPrivateFalse(Long dealId);
	    List<DealNote> findByUserId(Long userId);
	    
	    void deleteByDealId(Long dealId);

}
