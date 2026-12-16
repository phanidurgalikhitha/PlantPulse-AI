package com.plantpulse.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlertRequest(
        @NotBlank @Size(max=120) String title,
        @NotBlank String category,
        @NotBlank String severity,
        @NotBlank String team,
        @NotBlank String line,
        String detail,
        String status
) {}
