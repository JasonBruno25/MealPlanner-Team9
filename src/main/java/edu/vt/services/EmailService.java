/*
 * Created by Mikhail Schneide on 2025.12.8
 * Copyright © 2025 Mikhail Schneide. All rights reserved.
 */

package edu.vt.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

@ApplicationScoped
public class EmailService {

    public void sendEmail(String to, String subject, String body) throws MessagingException {
        // Set email server properties
        Properties emailServerProperties = System.getProperties();
        emailServerProperties.put("mail.smtp.port", "587");
        emailServerProperties.put("mail.smtp.auth", "true");
        emailServerProperties.put("mail.smtp.starttls.enable", "true");

        // Create Session
        Session emailSession = Session.getDefaultInstance(emailServerProperties, null);

        // Create Message
        MimeMessage htmlEmailMessage = new MimeMessage(emailSession);
        htmlEmailMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
        htmlEmailMessage.setSubject(subject);
        htmlEmailMessage.setContent(body, "text/html");

        // Send
        Transport transport = emailSession.getTransport("smtp");
        try {
            transport.connect("smtp.gmail.com", "CloudSDatVT@gmail.com", "mgfkorlebrcljhjl");
            transport.sendMessage(htmlEmailMessage, htmlEmailMessage.getAllRecipients());
        } finally {
            transport.close();
        }
    }
}