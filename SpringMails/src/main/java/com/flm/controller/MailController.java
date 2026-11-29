package com.flm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MailController {
	
	@Autowired
	JavaMailSender javaMailSender;
	
	@PostMapping("/send")
	public String sendEmail(@RequestParam String toEmail) {
		
		SimpleMailMessage mail = new SimpleMailMessage();
		mail.setTo(toEmail);
		mail.setSubject("Enrolled Successfully!!!");
		mail.setText("Thanks for successfully Enrolling Into Java Full Stack!!");
		mail.setCc("fayaz.sd@frontlinesedutech.com");
		
		javaMailSender.send(mail);
		
		return "Mail Sent Succesfully";
	}

}
