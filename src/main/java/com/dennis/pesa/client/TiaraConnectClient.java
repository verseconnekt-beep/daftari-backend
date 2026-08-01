package com.dennis.pesa.client;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange(
        url = "/api/messaging/sendsms",
        accept = MediaType.APPLICATION_JSON_VALUE,
        contentType = MediaType.APPLICATION_JSON_VALUE
)
public interface TiaraConnectClient {

    @PostExchange
    TiaraConnectSmsResponse sendSms(
            @RequestHeader("Authorization") String bearerToken,
            @RequestBody TiaraConnectSmsRequest request
    );
}
