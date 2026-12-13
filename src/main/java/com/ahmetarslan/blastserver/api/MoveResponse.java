package com.ahmetarslan.blastserver.api;

import com.ahmetarslan.blastserver.domain.MoveResult;
import com.ahmetarslan.blastserver.domain.Position;

import java.util.List;

public record MoveResponse(List<Position> cleared, List<String> board,
                           int score, int movesLeft, boolean finished) {

    public static MoveResponse from(MoveResult moveResult) {
        return new MoveResponse(moveResult.cleared(), moveResult.board().rows(),
                moveResult.score(), moveResult.movesLeft(), moveResult.finished());
    }
}
