package com.ahmetarslan.blastserver.domain;

import java.util.List;

public record Position(int x, int y) {
    List<Position> neighbors() {
        Position up = new Position(x, y - 1);
        Position down = new Position(x, y + 1);
        Position left = new Position(x - 1, y);
        Position right = new Position(x + 1, y);

        return List.of(up, down, left, right);
    }
}
