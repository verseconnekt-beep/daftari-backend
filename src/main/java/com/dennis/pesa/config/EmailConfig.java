package com.dennis.pesa.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "email")
public class EmailConfig {
    private String host;
    private Integer port;
    private String username;
    private String password;
    private String from;
    private String appName = "Pesa";
    private Boolean smtpAuth = Boolean.TRUE;
    private Boolean starttlsEnable = Boolean.TRUE;
    private Boolean starttlsRequired = Boolean.TRUE;
    private Boolean sslEnable = Boolean.FALSE;
    private Integer connectionTimeout = 5000;
    private Integer timeout = 10000;
    private Integer writeTimeout = 10000;
    private Boolean debug = Boolean.FALSE;
}
