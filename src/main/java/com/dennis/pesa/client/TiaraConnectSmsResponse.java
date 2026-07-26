package com.dennis.pesa.client;

import lombok.Data;

@Data
public class TiaraConnectSmsResponse {
    private String status;
    private String message;
    private String statusCode;
    private String msgId;
    private String cost;
}
