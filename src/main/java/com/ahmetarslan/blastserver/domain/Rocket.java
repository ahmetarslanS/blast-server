package com.ahmetarslan.blastserver.domain;

import java.util.Objects;

public record Rocket(Orientation orientation) implements Tile {
    public Rocket {
        Objects.requireNonNull(orientation, "Orientation cannot be null");
    }
}
