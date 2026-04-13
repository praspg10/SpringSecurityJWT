package com.example.demo.security;



import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {
	
	
	
	private static final SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
	
	private final int jwtExpiresMillSec = 300000;
	
	@Autowired
	private UserRepository userRepository;
	
	
	public String generateToken(String username)
	{
		Optional<User> user = userRepository.findByUsername(username);
		Set<Role>  roles = user.get().getRoles();
		
		
		return Jwts.builder()
						.setSubject(username)
						.claim( "roles", roles.stream().map( role->role.getName() ).collect(Collectors.joining(",")) )
						.setIssuedAt( new Date() )
						.setExpiration( new Date(new Date().getTime()+jwtExpiresMillSec) )
						.signWith(secretKey)
						.compact();
	}
	
	
	public String extractUsernameFromToken(String token)
	{
		
		return Jwts.parserBuilder()
					.setSigningKey(secretKey)
					.build()
					.parseClaimsJws(token)
					.getBody()
					.getSubject();
	}
	
	public Set<String> extractRolesFromToken(String token)
	{
		
		String roleStr = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody().get("roles",String.class);
		
		return Set.of(roleStr);
	}

	
	public boolean isTokenValid(String token)
	{
		try {
			Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
			return true;
		}catch(JwtException | IllegalArgumentException  e )
		{
			return false;
		}
	}
}
