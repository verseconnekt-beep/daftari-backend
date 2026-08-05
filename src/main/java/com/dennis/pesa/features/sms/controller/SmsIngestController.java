package com.dennis.pesa.features.sms.controller;

import com.dennis.pesa.features.sms.dto.*;
import com.dennis.pesa.features.sms.service.SmsIngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sms")
@RequiredArgsConstructor
public class SmsIngestController {

    private final SmsIngestionService smsIngestionService;

    @PostMapping("/ingest")
    public ResponseEntity<SmsIngestEnvelope<SmsIngestData>> ingestSingleSms(@Valid @RequestBody SmsIngestRequest request) {
        return ResponseEntity.ok(smsIngestionService.processSingleSms(request));
    }

    //...
    @PostMapping("/ingest/batch")
    public ResponseEntity<SmsIngestEnvelope<List<SmsIngestData>>> ingestBatchSms(
            @Valid @RequestBody BatchSmsIngestRequest batchRequest
    ) {
        return ResponseEntity.ok(smsIngestionService.processBatchSms(batchRequest));
    }
}
