/*
 * Created by Osman Balci on 2025.9.26
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.globals.Methods;
import edu.vt.services.EmailService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

/*
 The @Named class annotation designates the bean object created by this class
 as a Contexts and Dependency Injection (CDI) managed bean. The object reference
 of a CDI-managed bean can be @Inject'ed in another CDI-Managed bean so that
 the other CDI-managed bean can access the methods and properties of this bean.

 Using the Expression Language (EL) in Jakarta Face XHTML page, you can invoke a CDI-managed
 bean's method or set/get its property by using the logical name given with the 'value'
 parameter of the @Named annotation, e.g., #{emailController.methodName() or property name}
 */
@Named(value = "emailController")
/*
 The @RequestScoped annotation indicates that the user’s interaction with
 this CDI-managed bean will be active only in a single HTTP request.
 */
@RequestScoped

public class EmailController {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */
    private String emailTo;             // Contains only one email address to send email to
    private String emailCc;             // Contains comma separated multiple email addresses with no spaces
    private String emailSubject;        // Subject line of the email message
    private String emailBody;           // Email content created in HTML format

    @Inject
    EmailService emailService;

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public String getEmailTo() {
        return emailTo;
    }

    public void setEmailTo(String emailTo) {
        this.emailTo = emailTo;
    }

    public String getEmailCc() {
        return emailCc;
    }

    public void setEmailCc(String emailCc) {
        this.emailCc = emailCc;
    }

    public String getEmailSubject() {
        return emailSubject;
    }

    public void setEmailSubject(String emailSubject) {
        this.emailSubject = emailSubject;
    }

    public String getEmailBody() {
        return emailBody;
    }

    public void setEmailBody(String emailBody) {
        this.emailBody = emailBody;
    }

    //========================================================
    // Create Email Session and Transport Email in HTML Format
    //========================================================
    public void sendEmail() throws AddressException, MessagingException {
        if (emailBody.isEmpty()) {
            Methods.showMessage("Error", "Please enter your email message!", "");
            return;
        }

        try {
            // Call email service
            emailService.sendEmail(emailTo, emailSubject, emailBody);

            Methods.showMessage("Information", "Success!", "Email Message is Sent!");
        } catch (AddressException ae) {
            Methods.showMessage("Fatal Error", "Email Address Exception Occurred!",
                    "See: " + ae.getMessage());

        } catch (MessagingException me) {
            Methods.showMessage("Fatal Error",
                    "Email Messaging Exception Occurred! Internet Connection Required!",
                    "See: " + me.getMessage());
        }
    }
}
