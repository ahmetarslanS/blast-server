package com.ahmetarslan.blastserver.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private final Board sampleBoard = Board.fromRows("RRB", "RBB", "GGB");
    private final TileGenerator generator = new TileGenerator(123);
    private final Game sampleGame = new Game(sampleBoard, generator, 5);

    @Test
    void playShouldClearGroupAndAddScore() {
        MoveResult moveResult = sampleGame.play(new Position(0, 0));
        assertAll(
                () -> assertEquals(3, moveResult.cleared().size()),
                () -> assertEquals(30, moveResult.score()),
                () -> assertEquals(4, moveResult.movesLeft()),
                () -> assertFalse(moveResult.finished())
        );
    }

    @Test
    void playShouldRejectSingleTileWithoutChangingState() {
        Board board = Board.fromRows("RB");
        Game game = new Game(board, generator, 5);
        InvalidMoveException exception = assertThrows(InvalidMoveException.class,
                () -> game.play(new Position(0, 0)));
        assertAll(
                () -> assertEquals(0, game.score()),
                () -> assertEquals(5, game.movesLeft()),
                () -> assertTrue(exception.getMessage().contains("matching neighbors"))
        );
    }

    @Test
    void playShouldRejectTapOutsideBoard() {
        InvalidMoveException exception = assertThrows(InvalidMoveException.class,
                () -> sampleGame.play(new Position(5, 5)));
        assertTrue(exception.getMessage().contains("outside"));
    }

    @Test
    void playShouldFinishWhenNoMovesLeft() {
        Game game = new Game(sampleBoard, generator, 1);
        MoveResult result = game.play(new Position(0, 0));
        assertAll(
                () -> assertTrue(result.finished()),
                () -> assertTrue(game.isFinished())
        );
    }

    @Test
    void
    playShouldRejectMoveAfterGameFinished() {
        Game game = new Game(sampleBoard, generator, 1);
        game.play(new Position(0, 0));
        GameFinishedException exception = assertThrows(GameFinishedException.class,
                () -> game.play(firstValidTap(game.board())));
        assertTrue(exception.getMessage().contains("finished"));
    }

    @Test
    void constructorShouldRejectNonPositiveMoveLimit() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Game(sampleBoard, generator, 0));
        assertTrue(exception.getMessage().contains("must be positive"));
    }

    @Test
    void sameSeedAndSameTapsShouldGiveSameFinalBoardAndScore() {
        TileGenerator firstGenerator = new TileGenerator(111);
        TileGenerator secondGenerator = new TileGenerator(111);
        Board firstBoard = Board.random(8, 8, firstGenerator);
        Board secondBoard = Board.random(8, 8, secondGenerator);
        Game firstGame = new Game(firstBoard, firstGenerator, 10);
        Game secondGame = new Game(secondBoard, secondGenerator, 10);

        while (!secondGame.isFinished()) {
            Position firstValidTap = firstValidTap(firstGame.board());
            firstGame.play(firstValidTap);
            secondGame.play(firstValidTap);
        }
        assertAll(
                () -> assertEquals(firstGame.board(), secondGame.board()),
                () -> assertEquals(firstGame.score(), secondGame.score())
        );
    }

    private static Position firstValidTap(Board board) {
        for (int y = 0; y < board.height(); y++) {
            for (int x = 0; x < board.width(); x++) {
                Position position = new Position(x, y);
                if (board.findGroup(position).size() >= 2) {
                    return position;
                }
            }
        }
        throw new IllegalStateException("No valid tap on board");
    }
}
