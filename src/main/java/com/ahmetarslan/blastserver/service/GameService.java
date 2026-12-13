package com.ahmetarslan.blastserver.service;

import com.ahmetarslan.blastserver.domain.Game;
import com.ahmetarslan.blastserver.domain.MoveResult;
import com.ahmetarslan.blastserver.domain.Position;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public GameSession startGame(String playerId, Long seed, int width, int height, int moveLimit) {
        long actualSeed = (seed != null) ? seed : ThreadLocalRandom.current().nextLong();
        String id = UUID.randomUUID().toString();

        Game game = Game.start(width, height, moveLimit, actualSeed);
        GameSession gameSession = new GameSession(id, playerId, game);

        gameRepository.save(gameSession);
        return gameSession;
    }

    public MoveResult play(String gameId, Position tap) {
        GameSession session = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException("Game not found: " + gameId));

        MoveResult moveResult = session.game().play(tap);
        gameRepository.save(session);
        return moveResult;
    }
}
