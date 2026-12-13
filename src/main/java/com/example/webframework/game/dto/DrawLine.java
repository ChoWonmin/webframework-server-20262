package com.example.webframework.game.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DrawLine(
        @NotNull @Valid DrawPoint from,
        @NotNull @Valid DrawPoint to,
        @NotNull @Pattern(regexp = "#[0-9a-fA-F]{6}") String color,
        @NotNull @Min(1) @Max(20) Integer width
) {
}
