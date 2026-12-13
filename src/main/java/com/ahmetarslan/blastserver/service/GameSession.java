package com.ahmetarslan.blastserver.service;

import com.ahmetarslan.blastserver.domain.Game;

import java.util.Objects;

public record GameSession(String id, String playerId, Game game) {
    public GameSession {
        Objects.requireNonNull(id, "Session id cannot be null");
        Objects.requireNonNull(playerId, "Player id cannot be null");
        Objects.requireNonNull(game, "Game cannot be null");
    }
}
