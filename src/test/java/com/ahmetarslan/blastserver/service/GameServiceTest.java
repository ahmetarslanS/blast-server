package com.ahmetarslan.blastserver.service;

import com.ahmetarslan.blastserver.domain.Board;
import com.ahmetarslan.blastserver.domain.Game;
import com.ahmetarslan.blastserver.domain.Position;
import com.ahmetarslan.blastserver.domain.TileGenerator;
import com.ahmetarslan.blastserver.infra.InMemoryGameRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {
    private final InMemoryGameRepository repository = new InMemoryGameRepository();
    private final GameService service = new GameService(repository);

    @Test
    void startGameShouldSaveSession() {
        GameSession session = service.startGame("player-1", 42L, 8, 8, 10);
        GameSession saved = repository.findById(session.id()).orElseThrow();

        assertAll(
                () -> assertEquals("player-1", saved.playerId()),
                () -> assertEquals(10, saved.game().movesLeft())
        );
    }

    @Test
    void startGameWithSameSeedShouldCreateSameBoard() {
        GameSession firstSession = service.startGame("player-1", 42L, 8, 8, 10);
        GameSession secondSession = service.startGame("player-1", 42L, 8, 8, 10);

        assertAll(
                () -> assertEquals(firstSession.game().board(), secondSession.game().board()),
                () -> assertNotEquals(firstSession.id(), secondSession.id())
        );
    }

    @Test
    void startGameWithoutSeedShouldStillCreateGame() {
        GameSession session = service.startGame("player-1", null, 8, 8, 10);

        assertAll(
                () -> assertNotNull(session),
                () -> assertEquals(8, session.game().board().height()),
                () -> assertEquals(8, session.game().board().width())
        );
    }

    @Test
    void playShouldThrowWhenGameNotFound() {
        GameNotFoundException exception = assertThrows(GameNotFoundException.class,
                () -> service.play("unknown-id", new Position(0, 0)));
        assertTrue(exception.getMessage().contains("unknown-id"));
    }

    @Test
    void playShouldPersistGameState() {
        Game game = new Game(Board.fromRows("RRB", "RBB", "GGB"), new TileGenerator(1), 5);
        repository.save(new GameSession("game-1", "player-1", game));
        service.play("game-1", new Position(0, 0));
        GameSession session = repository.findById("game-1").orElseThrow();

        assertAll(
                () -> assertEquals(4, session.game().movesLeft()),
                () -> assertEquals(30, session.game().score())
        );
    }
}
