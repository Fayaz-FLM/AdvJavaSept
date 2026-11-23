package com.flm.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
	
	@GetMapping("/hi")
	@PreAuthorize("hasRole('USER')")
	public String hi() {
		return "Hi";
	}
	
	@GetMapping("/enrollments")
	@PreAuthorize("hasAnyRole('SUPERADMIN', 'ADMIN')")
	public String enrollments() {
		return "Hi You have access to view enrollments";
	}
	
	@GetMapping("/revenue")
	@PreAuthorize("hasRole('SUPERADMIN')")
	public String revenue() {
		return "Hi you have access to check revenue";
	}
}
