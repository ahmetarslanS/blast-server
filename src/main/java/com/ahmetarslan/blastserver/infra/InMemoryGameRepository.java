package com.ahmetarslan.blastserver.infra;

import com.ahmetarslan.blastserver.service.GameRepository;
import com.ahmetarslan.blastserver.service.GameSession;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryGameRepository implements GameRepository {
    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(GameSession gameSession) {
        sessions.put(gameSession.id(), gameSession);
    }

    @Override
    public Optional<GameSession> findById(String id) {
        return Optional.ofNullable(sessions.get(id));
    }
}
