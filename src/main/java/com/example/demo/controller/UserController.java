package com.example.demo.controller;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.security.JwtUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api")
public class UserController {
	
	@Autowired
	private JwtUtils jwtUtils;
	
	@Value("${role.admin}")
	private String roleAdmin;
	
	@Value("${role.user}")
	private String roleUser;
	 
	
	@GetMapping("/protected-data")
	public ResponseEntity<String> getProtectedData(@RequestHeader("Authorization") String token)
	{
		if(token!=null && token.startsWith("Bearer"))
		{
			String jwtToken=token.substring(7);
			log.info(" jwtToken :::::"+jwtToken);
			try
			{
				if(jwtUtils.isTokenValid(jwtToken) )
				{
					String username = jwtUtils.extractUsernameFromToken(jwtToken);
					log.info(" username :::::"+username);
					
					Set<String> roles = jwtUtils.extractRolesFromToken(jwtToken);
					
					log.info(" roles :::::"+roles);
					if(roles.contains(roleAdmin))
					{
						return ResponseEntity.ok(
								"Welcome "+username+" , Here is the "+roles+" sepecific data ");
					}else if(roles.contains(roleUser))
					{
						return ResponseEntity.ok(
								"Welcome "+username+" , Here is the "+roles+" sepecific data ");
					}else
					{
						return ResponseEntity.status(403).body(
								"Access denied, you dont have necessary roles ");
					}
				}
				
			}catch(Exception ex)
			{
				return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
						"Invalid Token ");
			}
		}
		
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
				"Authorization is failed, header is invalid  ");
	}
}
