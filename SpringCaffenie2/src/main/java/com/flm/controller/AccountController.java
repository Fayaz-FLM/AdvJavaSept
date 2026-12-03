package com.flm.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.flm.model.Account;
import com.flm.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
	
	private final AccountService accountService;
	
	@PostMapping
	public Account createAccount(@RequestBody Account account) {
		
		return accountService.createAccount(account);
	}
	
	@GetMapping("/get/{id}")
	public Account getAccountById(@PathVariable long id) {
		return accountService.getAccountById(id);
	}
	
	@PutMapping("/update/{id}")
	public Account updateAccount(@PathVariable long id,@RequestBody Account account) {
		return accountService.updateAccount(id,account);
	}
	
	@DeleteMapping("/delete/{id}")
	public String deleteAccount(@PathVariable long id) {
		return accountService.deleteAccount(id);
	}
}
