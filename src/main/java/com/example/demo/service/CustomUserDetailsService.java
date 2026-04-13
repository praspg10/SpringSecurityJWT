package com.example.demo.service;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;


@Service
public class CustomUserDetailsService implements UserDetailsService{

	@Autowired
	private UserRepository userRepository;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		
		User userfromDB = userRepository.findByUsername(username)
											.orElseThrow(()-> 
												new UsernameNotFoundException("User name Not found "+username));
		
		
		org.springframework.security.core.userdetails.User  userReturn 
									= new org.springframework.security.core.userdetails.User(
											userfromDB.getUsername(),
											userfromDB.getPassword(),
											userfromDB.getRoles()
													.stream().map(
															role->new SimpleGrantedAuthority
																	( role.getName()) )
																		.collect( Collectors.toList() ) );
											
											
		return userReturn;
	}

}
