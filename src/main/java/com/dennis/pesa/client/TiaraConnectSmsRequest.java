package com.dennis.pesa.client;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TiaraConnectSmsRequest {
    private String from;
    private String to;
    private String message;
    private String refId;
    private int messageType;
}
