package com.example.demo.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	
	   private final AuthService authService;
	    
	    @PostMapping("/login")
	    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
	        LoginResponse response = authService.login(loginRequest);
	        return ResponseEntity.ok(response);
	    }
	    
	    @GetMapping("/me")
	    public ResponseEntity<UserDto> getCurrentUser() {
	        User user = authService.getCurrentUser();
	        UserDto userDto = new UserDto();
	        userDto.setId(user.getId());
	        userDto.setUsername(user.getUsername());
	        userDto.setEmail(user.getEmail());
	        userDto.setFirstName(user.getFirstName());
	        userDto.setLastName(user.getLastName());
	        userDto.setRole(user.getRole());
	        userDto.setDepartment(user.getDepartment());
	        return ResponseEntity.ok(userDto);
	    }

}
