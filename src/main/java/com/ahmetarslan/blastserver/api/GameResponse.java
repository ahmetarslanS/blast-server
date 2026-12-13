package com.ahmetarslan.blastserver.api;

import com.ahmetarslan.blastserver.service.GameSession;

import java.util.List;

public record GameResponse(String gameId, String playerId, List<String> board,
                           int score, int movesLeft, boolean finished) {

    public static GameResponse from(GameSession gameSession) {
        return new GameResponse(gameSession.id(),
                gameSession.playerId(), gameSession.game().board().rows(),
                gameSession.game().score(), gameSession.game().movesLeft(),
                gameSession.game().isFinished());
    }
}
