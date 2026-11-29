package com.flm.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.flm.dao.PersonRepository;
import com.flm.model.Authority;
import com.flm.model.Person;

@Service
public class CustomUserDetailsService implements UserDetailsService{
	
	@Autowired
	PersonRepository personRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		Person person = personRepository.findByUsername(username);
		
		List<Authority> authrorities = person.getAuthrority();
		
		List<GrantedAuthority> grantedAuthorities = new ArrayList<GrantedAuthority>();
		
		for(Authority authority : authrorities) {
			
			String role = authority.getRole();
			
			SimpleGrantedAuthority grantedAuthority = new SimpleGrantedAuthority("ROLE_" + role);
			
			grantedAuthorities.add(grantedAuthority);
		}
		
		return User
			.builder()
			.username(person.getUsername())
			.password(person.getPassword())
			.authorities(grantedAuthorities)
			.build();
	}
	
	

}
