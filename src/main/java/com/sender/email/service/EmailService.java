package com.sender.email.service;
import org.springframework.web.multipart.MultipartFile;

import com.sender.email.model.Email;


public interface EmailService {

	void sendMailWithAttachment(Email emailDetails);
	void readMailFromInbox();
}
