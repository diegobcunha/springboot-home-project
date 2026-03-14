package com.diegocunha.javaproject.spring.project.demo.product.dto;

import java.time.Instant;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message
) {}
