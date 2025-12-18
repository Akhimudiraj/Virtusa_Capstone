package com.example.demo.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.DealContact;

import java.util.List;

@Repository
public interface DealContactRepository extends JpaRepository<DealContact, Long> {

	  
		    
		    List<DealContact> findByDealId(Long dealId);
		    List<DealContact> findByDealIdAndIsPrimaryTrue(Long dealId);
		    void deleteByDealId(Long dealId);
}
