package com.example.demo.dto;

import java.util.Set;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RegisterRequest {

	
	private String username;
	private String password;
	private Set<String> roles;
}
