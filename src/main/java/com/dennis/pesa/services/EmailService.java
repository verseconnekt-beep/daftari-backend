package com.dennis.pesa.services;

import com.dennis.pesa.config.EmailConfig;
import com.dennis.pesa.config.MailSenderFactory;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final MailSenderFactory mailSenderFactory;
    private final TemplateEngine templateEngine;
    private final EmailConfig emailConfig;

    public void sendOtpEmail(String email, String otp, int expiresInMinutes, String type) {
        log.info("Sending OTP email: email={}, type={}, expiresInMinutes={}", email, type, expiresInMinutes);
        String subject = "REGISTER".equals(type)
                ? "Verify your email address"
                : "Reset your password";

        String purpose = "REGISTER".equals(type)
                ? "Use this code to verify your email and continue registration."
                : "Use this code to verify your identity and reset your password.";

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("name", extractName(email));
        context.setVariable("otp", otp);
        context.setVariable("expiresMinutes", expiresInMinutes);
        context.setVariable("purpose", purpose);
        context.setVariable("appName", emailConfig.getAppName());

        String html = templateEngine.process("verification-email", context);
        sendHtmlEmail(email, subject, html);
        log.info("OTP email sent: email={}, type={}", email, type);
    }

    private void sendHtmlEmail(String to, String subject, String html) {
        validateEmailConfig();
        try {
            JavaMailSender sender = mailSenderFactory.buildSender();
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(resolveFromAddress());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            sender.send(message);
        } catch (MailException ex) {
            log.error("MailException while sending email: to={}, subject={}", to, subject, ex);
            throw new IllegalStateException("Failed to send verification email. Check SMTP host/port/credentials/TLS and sender address.", ex);
        } catch (MessagingException ex) {
            log.error("MessagingException while preparing/sending email: to={}, subject={}", to, subject, ex);
            throw new IllegalStateException("Failed to send verification email", ex);
        }
    }

    private String resolveFromAddress() {
        if (emailConfig.getFrom() != null && emailConfig.getFrom().contains("@")) {
            return emailConfig.getFrom();
        }
        return emailConfig.getUsername();
    }

    private void validateEmailConfig() {
        if (isBlank(emailConfig.getHost()) || emailConfig.getPort() == null || isBlank(emailConfig.getUsername()) || isBlank(emailConfig.getPassword())) {
            throw new IllegalStateException("SMTP is not configured. Set EMAIL_HOST, EMAIL_PORT, EMAIL_USERNAME and EMAIL_PASSWORD.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String extractName(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return "there";
        }
        return email.substring(0, email.indexOf('@'));
    }
}
