package com.sender.email.service.impl;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.sender.email.model.Email;
import com.sender.email.service.EmailService;

import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.SubjectTerm;

@Service
public class EmailServiceImpl implements EmailService {

	@Autowired
	JavaMailSender javaMailSender;

	@Override
	public void sendMailWithAttachment(Email emailDetails) {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper;

		try {
			mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
			mimeMessageHelper.setFrom(emailDetails.getFrom());
			mimeMessageHelper.setTo(emailDetails.getTo());
			mimeMessageHelper.setText(emailDetails.getDescription());
			mimeMessageHelper.setSubject(emailDetails.getSubject());

			try {
				mimeMessageHelper.addAttachment(emailDetails.getFile().getOriginalFilename(),
				        new ByteArrayResource(emailDetails.getFile().getBytes()));
			} catch (IOException e) {
				e.printStackTrace();
			}
			javaMailSender.send(mimeMessage);
		}
		catch (MessagingException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void readMailFromInbox() {
		String host = "imap.gmail.com";
        String username = "myatmin238927@gmail.com";
        String password = "wlsq rbrm ucdk gpqb"; 

        Properties props = new Properties();	//to config the email session
        props.put("mail.store.protocol", "imaps");	//configure java mail

        try {
            Session session = Session.getDefaultInstance(props, null); //to manage the mail server
            Store store = session.getStore("imaps"); 	//JavaMailClass represented the mail server and is used to connect ,
											            //retrieve specific folder 
											            //and reading email
            store.connect(host, username, password);	//connect to the mail server

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            //read all emails from inbox
            retrieveAllEmails(inbox);

            //get emails by subject keyword 
//            String subKeyword = "Test 1";
//            retrieveEmailsBySubject(inbox, subKeyword);
            
            inbox.close(false);
            store.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
		
	}
	
	private void processEmail(Message message) throws Exception {
	    if (message.isMimeType("multipart/*")) {
	        Multipart multipart = (Multipart) message.getContent();

	        for (int i = 0; i < multipart.getCount(); i++) {
	            BodyPart part = multipart.getBodyPart(i);
	            String disposition = part.getDisposition(); //return "description", "attachment" , "file"
	            
	            //for text inside email body
	            if (Part.ATTACHMENT == null || !Part.ATTACHMENT.equalsIgnoreCase(disposition)) {
	                if (part.isMimeType("text/plain") || part.isMimeType("text/html")) {
	                    String description = part.getContent().toString();
	                    System.out.println("Email Description: " + description);
	                    
	                }
	            }

	            // for attachment file
	            if (Part.ATTACHMENT.equalsIgnoreCase(disposition)) {
	            	String url = "C:/Users/myatminko/workspace/PdfFiles Output/";
	            	
	                String fileName = part.getFileName();
	                System.out.println("File Name: " + fileName);
	                
	                InputStream is = part.getInputStream();

                    FileOutputStream fos = new FileOutputStream(url + fileName);
                    byte[] file = is.readAllBytes();  
                    fos.write(file);                  
                    fos.close();                     


                    System.out.println("Attachment saved: " + fileName);
	            }
	        }
	    } else if (message.isMimeType("text/plain")) {
	        // text without attachment file
	        String description = message.getContent().toString();
	        System.out.println("Email Description: " + description);
	    }
	}



	private void retrieveAllEmails(Folder inbox) throws MessagingException {
		Message[] messages = inbox.getMessages();

		System.out.println("Number of emails: " + messages.length);
		for (int i = 0; i < Math.min(30,messages.length); i++) {
		    Message message = messages[i];
		    System.out.println("---------------------------------");
		    System.out.println("Subject: " + message.getSubject());
		    System.out.println("From: " + message.getFrom()[0]);
		}
	}

	private void retrieveEmailsBySubject(Folder inbox, String subKeyword) throws Exception {
		SearchTerm searchTerm = new SubjectTerm(subKeyword);
		Message[] messages = inbox.search(searchTerm);
		System.out.println("Number of emails: " + messages.length);
		
		for(Message msg: messages) {
			System.out.println("Subject: " + msg.getSubject());
			System.out.println("From: " + msg.getFrom()[0]);
			processEmail(msg);
		}
	}
}
