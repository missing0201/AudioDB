package com.pm.playerservice.dto.request;

import com.pm.playerservice.dto.request.PlayerRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ComboRequestDTO(@NotBlank String brand, @NotBlank String model,
                              @NotNull @Valid DacSpecRequest dacSpec,
                              @NotNull @Valid AmpSpecRequest ampSpec,
                              @Size(max = 500) @Pattern(regexp = "^/api/media/[0-9a-fA-F-]{36}(\\?size=(thumb|medium|full))?$", message = "imageUrl must be a media-service URL") String imageUrl) implements PlayerRequest {}