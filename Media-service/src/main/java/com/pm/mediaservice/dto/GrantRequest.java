package com.pm.mediaservice.dto;

import jakarta.validation.constraints.NotBlank;

public record GrantRequest(@NotBlank String userId) {}