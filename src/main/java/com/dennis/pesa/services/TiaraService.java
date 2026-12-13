package com.dennis.pesa.services;

import com.dennis.pesa.client.TiaraConnectClient;
import com.dennis.pesa.client.TiaraConnectSmsRequest;
import com.dennis.pesa.client.TiaraConnectSmsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TiaraService {
    private final TiaraConnectClient tiaraConnectClient;

    @Value("${tiara.api-key:eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI3NTIiLCJvaWQiOjc1MiwidWlkIjoiMzkzNjhmY2MtMWE1NC00ZDI3LWIzNGQtOTMxYzcyMTZiNDQ4IiwiYXBpZCI6ODgyLCJpYXQiOjE3ODg3Njk2MzcsImV4cCI6MjEyODc2OTYzN30.tffEVjiEitf0KIQ5pD_7Cktth6zHLrwyvSxa3yRLUueCBD49OS0_OONytYkwOls07eJEK_3JQcZ6eqNAu2_gTA}")
    private String apiKey;

    @Value("${tiara.sender-id:TIARA}")
    private String senderId;

    public TiaraConnectSmsResponse sendOtp(String phoneNumber, String otp, int expiresInMinutes) {
        String message = "Your OTP is " + otp + ". It expires in " + expiresInMinutes + " minutes.";
        return sendSms(phoneNumber, message);
    }

    public TiaraConnectSmsResponse sendPasswordResetOtp(String phoneNumber, String otp, int expiresInMinutes) {
        String message = "Use OTP " + otp + " to reset your password. It expires in " + expiresInMinutes + " minutes.";
        return sendSms(phoneNumber, message);
    }

    private TiaraConnectSmsResponse sendSms(String phoneNumber, String message) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Tiara API key is not configured");
        }

        TiaraConnectSmsRequest request = TiaraConnectSmsRequest.builder()
                .from(senderId)
                .to(phoneNumber)
                .message(message)
                .refId(UUID.randomUUID().toString())
                .build();

        log.info("Calling Tiara Connect API [number={}, sender={}]", phoneNumber, senderId);

        TiaraConnectSmsResponse response = tiaraConnectClient.sendSms("Bearer " + apiKey, request);

        log.info("Tiara Connect response [status={}, statusCode={}, msgId={}, cost={}]",
                response.getStatus(), response.getStatusCode(), response.getMsgId(), response.getCost());

        return response;
    }
}
