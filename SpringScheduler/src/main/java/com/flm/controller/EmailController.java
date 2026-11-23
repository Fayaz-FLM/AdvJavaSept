package com.flm.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class EmailController {
	
	@Scheduled(cron = "0 42 20 * * *")
	public void sendEmail() {
		System.out.println("Sent Email.....");
	}

}
