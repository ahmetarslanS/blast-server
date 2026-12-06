package com.ahmetarslan.blastserver.domain;

import java.util.List;

public record Position(int x, int y) {
    List<Position> neighbors() {
        Position topNeighborPosition = new Position(x, y - 1);
        Position bottomNeighborPosition = new Position(x, y + 1);
        Position leftNeighborPosition = new Position(x - 1, y);
        Position rightNeighborPosition = new Position(x + 1, y);

        return List.of(topNeighborPosition, bottomNeighborPosition, leftNeighborPosition, rightNeighborPosition);
    }
}
