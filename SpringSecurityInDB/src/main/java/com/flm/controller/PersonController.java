package com.flm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.flm.dto.PersonDetailsDTO;
import com.flm.dto.SignUpRequestDTO;
import com.flm.service.PersonService;

@RestController
public class PersonController {
	
	@Autowired
	PersonService personService;
	
	@PostMapping("/signup")
	public PersonDetailsDTO signup(@RequestBody SignUpRequestDTO signUpRequestDTO) {
		return personService.signup(signUpRequestDTO);
	}
	
	@GetMapping("/hi")
	public String hi() {
		return "Hi";
	}

}
