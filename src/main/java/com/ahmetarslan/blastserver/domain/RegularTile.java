package com.ahmetarslan.blastserver.domain;

import java.util.Objects;

public record RegularTile(TileColor color) implements Tile {
    public RegularTile {
        Objects.requireNonNull(color, "Tile color cannot be null");
    }
}
