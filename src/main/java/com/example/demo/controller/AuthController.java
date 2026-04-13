package com.example.demo.controller;


import java.util.HashSet;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtils;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PutMapping;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final JwtUtils jwtUtils;
	
	
	
	
	public AuthController(AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder,
			UserRepository userRepository, RoleRepository roleRepository, JwtUtils jwtUtils) {
		super();
		this.authenticationManager = authenticationManager;
		this.passwordEncoder = passwordEncoder;
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.jwtUtils = jwtUtils;
	}
	
	@PostMapping("/register")
	public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest)
	{
		log.info(" registerRequest.getUsername(): "+registerRequest.getUsername()
						+", registerRequest.getPassword() :"+registerRequest.getPassword()
						+", registerRequest.getRoles() :"+registerRequest.getRoles().toString());
		
		if(userRepository.findByUsername(registerRequest.getUsername()).isPresent())
		{
			return  ResponseEntity.badRequest().body("Username is already exist");
		}else
		{
			User newuser = new User();
			newuser.setUsername(registerRequest.getUsername());
			newuser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
			
			Set<Role> roles = new HashSet<Role>();
			
			for(String roleName : registerRequest.getRoles())
			{
				Role role = roleRepository.findRoleByName(roleName)
											.orElseThrow(
											()-> new RuntimeException("Role is not exist"+roleName));
				roles.add(role);
			}
			newuser.setRoles(roles);
			userRepository.save(newuser);
			return ResponseEntity.ok("User registered successfully!");
		}
	}
	
	@PutMapping("/login")
	public ResponseEntity<String> login(@RequestBody User loginUser)
	{
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginUser.getUsername(), loginUser.getPassword()));
		} catch (AuthenticationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			log.error("AuthenticationException "+ e.getMessage()+"\n"+e.getStackTrace());
		}
		
		String token = jwtUtils.generateToken(loginUser.getUsername());
		
		return ResponseEntity.ok(token);
	}
	
	
	
	
}
