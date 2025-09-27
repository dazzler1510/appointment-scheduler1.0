package com.example.appointmentscheduler.dto;

import org.springframework.web.multipart.MultipartFile;

public record ImageInputRequest(
        MultipartFile image,
        String overrideText // optional: if provided, bypass OCR and use this text
) {}
