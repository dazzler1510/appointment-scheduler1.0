package com.example.appointmentscheduler.dto;

import java.util.Map;

public record EntitiesResponse(
        Map<String, String> entities,
        double entities_confidence
) {}
