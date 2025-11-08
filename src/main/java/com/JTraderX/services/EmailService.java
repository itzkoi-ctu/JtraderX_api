//package com.JTraderX.services;
//
//import jakarta.mail.MessagingException;
//import jakarta.mail.internet.MimeMessage;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.mail.MailException;
//import org.springframework.mail.MailSendException;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class EmailService {
//     private final JavaMailSender javaMailSender;
//
//
//     @Value("${spring.mail.username}")
//     private String from;
//     public void sendVerificationOtpEmail(String email, String otp) throws MessagingException {
//          MimeMessage mimeMessage = javaMailSender.createMimeMessage();
//          MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage,"utf-8");
//
//          String subject = "Verification OTP Code";
//          String text = "Your verification code is: " + otp;
//
//          mimeMessageHelper.setFrom(email);
//          mimeMessageHelper.setSubject(subject);
//          mimeMessageHelper.setText(text);
//          mimeMessageHelper.setTo(email);
//
//          try {
//               javaMailSender.send(mimeMessage);
//          }
//          catch (MailException e) {
//               throw new MailSendException(e.getMessage());
//          }
//     }
//     public void sendTransactionEmail(String to, String subject, String body){
//          SimpleMailMessage mailMessage= new SimpleMailMessage();
//          mailMessage.setFrom(from);
//          mailMessage.setTo(to);
//          mailMessage.setSubject(subject);
//          mailMessage.setText(body);
//
//          javaMailSender.send(mailMessage);
//     }
//}
package com.JTraderX.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
     private final JavaMailSender javaMailSender;

     @Value("${spring.mail.username}")
     private String from;

     public void sendVerificationOtpEmail(String email, String otp) throws MessagingException {
          MimeMessage mimeMessage = javaMailSender.createMimeMessage();
          MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, "utf-8");

          String subject = "Verification OTP Code";
          String text = "Your verification code is: " + otp;

          mimeMessageHelper.setFrom(from);
          mimeMessageHelper.setTo(email);
          mimeMessageHelper.setSubject(subject);
          mimeMessageHelper.setText(text);

          try {
               javaMailSender.send(mimeMessage);
          } catch (MailException e) {
               throw new MailSendException("Failed to send OTP email: " + e.getMessage());
          }
     }

     public void sendTransactionEmail(String to, String subject, String body) {
          SimpleMailMessage mailMessage = new SimpleMailMessage();
          mailMessage.setFrom(from);
          mailMessage.setTo(to);
          mailMessage.setSubject(subject);
          mailMessage.setText(body);

          try {
               javaMailSender.send(mailMessage);
          } catch (MailException e) {
               throw new MailSendException("Failed to send transaction email: " + e.getMessage());
          }
     }
}