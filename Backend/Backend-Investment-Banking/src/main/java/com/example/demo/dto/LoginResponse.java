package com.example.demo.dto;

import lombok.Data;

@Data
public class LoginResponse {
	
	 private String token;
	    private String type = "Bearer";
	    private Long id;
	    private String username;
	    private String email;
	    private String role;
	    private String firstName;
	    private String lastName;
	    
	    public LoginResponse(String token, Long id, String username, String email, 
	                        String role, String firstName, String lastName) {
	        this.token = token;
	        this.id = id;
	        this.username = username;
	        this.email = email;
	        this.role = role;
	        this.firstName = firstName;
	        this.lastName = lastName;
	    }

}
