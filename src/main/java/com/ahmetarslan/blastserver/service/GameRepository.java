package com.ahmetarslan.blastserver.service;

import java.util.Optional;

public interface GameRepository {
    void save(GameSession gameSession);

    Optional<GameSession> findById(String id);
}
