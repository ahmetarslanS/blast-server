package com.ahmetarslan.blastserver.domain;

import java.util.List;

public record MoveResult(List<Position> cleared, Board board, int score, int movesLeft, boolean finished) {
    public MoveResult {
        cleared = List.copyOf(cleared);
    }
}
