package com.ahmetarslan.blastserver.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateGameRequest(@NotBlank String playerId, Long seed, @Min(4) @Max(12) Integer size,
                                @Min(1) @Max(100) Integer moveLimit) {
    public CreateGameRequest {
        if (size == null) {
            size = 8;
        }
        if (moveLimit == null) {
            moveLimit = 20;
        }
    }
}
