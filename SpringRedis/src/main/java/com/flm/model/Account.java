package com.flm.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long accountId;
	
	private long accountNumber;
	
	private String name;
	
	private String ifscCode;
	
	private double balance;
	
	private String branch;

	public Account(long accountNumber, String name, String ifscCode, double balance, String branch) {
		this.accountNumber = accountNumber;
		this.name = name;
		this.ifscCode = ifscCode;
		this.balance = balance;
		this.branch = branch;
	}
	
	
}
