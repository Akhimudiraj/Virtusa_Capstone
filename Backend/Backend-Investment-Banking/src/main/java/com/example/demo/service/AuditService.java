package com.example.demo.service;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.AuditLog;
import com.example.demo.entity.User;
import com.example.demo.repository.AuditRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {
	
	  private final AuditRepository auditRepository;
	    private final HttpServletRequest request;
	    
	    @Transactional
	    public void logAction(User user, String action, String entityType, Long entityId, String details) {
	        AuditLog auditLog = new AuditLog();
	        auditLog.setUser(user);
	        auditLog.setUsername(user.getUsername());
	        auditLog.setAction(action);
	        auditLog.setEntityType(entityType);
	        auditLog.setEntityId(entityId);
	        auditLog.setDetails(details);
	        auditLog.setIpAddress(getClientIp());
	        auditLog.setUserAgent(request.getHeader("User-Agent"));
	        auditLog.setCreatedAt(LocalDateTime.now());
	        
	        auditRepository.save(auditLog);
	    }
	    
	    @Transactional
	    public void logAction(User user, String action, String entityType, Long entityId, 
	                         String oldValue, String newValue, String details) {
	        AuditLog auditLog = new AuditLog();
	        auditLog.setUser(user);
	        auditLog.setUsername(user.getUsername());
	        auditLog.setAction(action);
	        auditLog.setEntityType(entityType);
	        auditLog.setEntityId(entityId);
	        auditLog.setOldValue(oldValue);
	        auditLog.setNewValue(newValue);
	        auditLog.setDetails(details);
	        auditLog.setIpAddress(getClientIp());
	        auditLog.setUserAgent(request.getHeader("User-Agent"));
	        auditLog.setCreatedAt(LocalDateTime.now());
	        
	        auditRepository.save(auditLog);
	    }
	    
	    private String getClientIp() {
	        String xfHeader = request.getHeader("X-Forwarded-For");
	        if (xfHeader != null) {
	            return xfHeader.split(",")[0];
	        }
	        return request.getRemoteAddr();
	    }

}
