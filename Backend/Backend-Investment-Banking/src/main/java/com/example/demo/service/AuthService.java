package com.example.demo.service;


import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtTokenProvider;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
	
	   private final AuthenticationManager authenticationManager;
	    private final JwtTokenProvider tokenProvider;
	    private final UserRepository userRepository;
	    private final PasswordEncoder passwordEncoder;
	    
	    @Transactional
	    public LoginResponse login(LoginRequest loginRequest) {
	        Authentication authentication = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(
	                loginRequest.getUsername(),
	                loginRequest.getPassword()
	            )
	        );
	        
	        SecurityContextHolder.getContext().setAuthentication(authentication);
	        String jwt = tokenProvider.generateToken(authentication);
	        
	        User user = userRepository.findByUsername(loginRequest.getUsername())
	                .orElseThrow(() -> new RuntimeException("User not found"));
	        
	        // Update last login
	        user.setLastLogin(LocalDateTime.now());
	        userRepository.save(user);
	        
	        return new LoginResponse(
	            jwt,
	            user.getId(),
	            user.getUsername(),
	            user.getEmail(),
	            user.getRole().name(),
	            user.getFirstName(),
	            user.getLastName()
	        );
	    }
	    
	    @Transactional(readOnly = true)
	    public User getCurrentUser() {
	        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	        String username = authentication.getName();
	        return userRepository.findByUsername(username)
	                .orElseThrow(() -> new RuntimeException("User not found"));
	    }

}
