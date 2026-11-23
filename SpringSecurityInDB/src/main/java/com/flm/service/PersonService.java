package com.flm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.flm.dao.PersonRepository;
import com.flm.dto.PersonDetailsDTO;
import com.flm.dto.SignUpRequestDTO;
import com.flm.model.Person;

@Service
public class PersonService {
	
	@Autowired
	PasswordEncoder passwordEncoder;
	
	@Autowired
	PersonRepository personRepository;

	public PersonDetailsDTO signup(SignUpRequestDTO signUpRequestDTO) {
		
		Person person = new Person();
		
		person.setUsername(signUpRequestDTO.getUsername());
		person.setPassword(passwordEncoder.encode(signUpRequestDTO.getPassword()));
		
		Person savedPerson = personRepository.save(person);
		
		return PersonDetailsDTO.builder()
					.personId(savedPerson.getPersonId())
					.username(savedPerson.getUsername())
					.build();
	}

}
