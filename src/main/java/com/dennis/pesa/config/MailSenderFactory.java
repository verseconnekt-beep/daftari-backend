package com.dennis.pesa.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailSenderFactory {

    private final EmailConfig emailConfig;

    public JavaMailSender buildSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(emailConfig.getHost());
        sender.setPort(emailConfig.getPort());
        sender.setUsername(emailConfig.getUsername());
        sender.setPassword(emailConfig.getPassword());

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(emailConfig.getSmtpAuth()));
        props.put("mail.smtp.starttls.enable", String.valueOf(emailConfig.getStarttlsEnable()));
        props.put("mail.smtp.starttls.required", String.valueOf(emailConfig.getStarttlsRequired()));
        props.put("mail.smtp.ssl.enable", String.valueOf(emailConfig.getSslEnable()));
        props.put("mail.smtp.ssl.trust", emailConfig.getHost());
        props.put("mail.smtp.connectiontimeout", String.valueOf(emailConfig.getConnectionTimeout()));
        props.put("mail.smtp.timeout", String.valueOf(emailConfig.getTimeout()));
        props.put("mail.smtp.writetimeout", String.valueOf(emailConfig.getWriteTimeout()));
        props.put("mail.debug", String.valueOf(emailConfig.getDebug()));

        log.info("JavaMailSender built for host={}:{}", emailConfig.getHost(), emailConfig.getPort());
        return sender;
    }
}
