package com.flm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flm.dao.PersonRepository;
import com.flm.model.Person;
import com.flm.security.JWTService;

@Service
public class PersonService {
	
	@Autowired
	PersonRepository personRepository;
	
	@Autowired
	PasswordEncoder passwordEncoder;
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	@Autowired
	JWTService jwtService;
	
	public Person signup(Person person) {
		
		String encodedPassword = passwordEncoder.encode(person.getPassword());
		
		person.setPassword(encodedPassword);
		return personRepository.save(person);
		
	}
	
	public String login(Person person) {
		
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(person.getUsername(), person.getPassword()));
			return jwtService.generateToken(person.getUsername());
		}
		catch(Exception ex) {
			return null;
		}
	}
}
