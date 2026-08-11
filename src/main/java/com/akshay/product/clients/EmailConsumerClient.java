package com.akshay.product.clients;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;

import com.akshay.product.dtos.emails.EmailRequestDto;
import com.akshay.product.utils.EmailUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumerClient {

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "signup", groupId = "emailService")
    public void sendEmail(String message){
        String mailUsername = System.getenv("MAIL_USERNAME");
        String mailAppPassword = System.getenv("MAIL_APP_PASSWORD");

        if (mailUsername == null || mailUsername.isBlank()
                || mailAppPassword == null || mailAppPassword.isBlank()) {
            throw new IllegalStateException(
                    "MAIL_USERNAME and MAIL_APP_PASSWORD must be configured");
        }


        try{
            EmailRequestDto emailRequestDto = objectMapper.readValue(message, EmailRequestDto.class);

            //Login to Send Email//

            Properties props = new Properties();
            props.put("mail.smtp.host", "smtp.gmail.com"); //SMTP Host
            props.put("mail.smtp.port", "587"); //TLS Port
            props.put("mail.smtp.auth", "true"); //enable authentication
            props.put("mail.smtp.starttls.enable", "true"); //enable STARTTLS

            //create Authenticator object to pass in Session.getInstance argument
            Authenticator auth = new Authenticator() {
                //override the getPasswordAuthentication method
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUsername, mailAppPassword);
                }
            };
            Session session = Session.getInstance(props, auth);

            EmailUtil.sendEmail(session, mailUsername, emailRequestDto.getTo(), emailRequestDto.getSubject(), emailRequestDto.getBody());

        }catch (JsonProcessingException e){
            throw new RuntimeException("Issue in converting email dto object");
        }
    }
}
