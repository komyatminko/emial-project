package com.sender.email.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.sender.email.model.Email;
import com.sender.email.service.EmailService;

@Controller
public class EmailController {

	@Autowired
	EmailService emailService;
		
    @GetMapping("/email-form")
    public String showForm(Model model) {
        model.addAttribute("email", new Email());
        return "email"; 
    }

    @PostMapping("/email-send")
    public String sendEmail(
            @ModelAttribute Email email) {
    	
    	emailService.sendMailWithAttachment(email);
    	
        return "success";
    }
    
    @GetMapping("/read-email")
    public String readEmail() {
    	emailService.readMailFromInbox();
    	return "reader";
    }
    
    
}

