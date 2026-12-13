package com.ahmetarslan.blastserver.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MoveRequest(@NotNull @Min(0) Integer x, @NotNull @Min(0) Integer y) {
}
