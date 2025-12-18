package com.example.demo.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.DealDocument;

import java.util.List;

@Repository
public interface DealDocumentRepository extends JpaRepository<DealDocument, Long> {
	 
	    
	    List<DealDocument> findByDealId(Long dealId);
	    List<DealDocument> findByUserId(Long userId);
	    void deleteByDealId(Long dealId);

}
