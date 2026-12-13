package com.ahmetarslan.blastserver.domain;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Game {
    private static final int POINTS_PER_TILE = 10;
    private static final int MIN_GROUP_SIZE = 2;

    private Board board;
    private final TileGenerator generator;
    private int score;
    private int movesLeft;

    public Game(Board board, TileGenerator generator, int moveLimit) {
        if (moveLimit <= 0) {
            throw new IllegalArgumentException("Move limit must be positive, got " + moveLimit);
        }
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(generator, "TileGenerator cannot be null");
        this.board = board;
        this.generator = generator;
        this.movesLeft = moveLimit;
    }

    public static Game start(int width, int height, int moveLimit, long seed) {
        TileGenerator tileGenerator = new TileGenerator(seed);
        Board board = Board.random(width, height, tileGenerator);
        return new Game(board, tileGenerator, moveLimit);
    }

    public MoveResult play(Position tap) {
        if (isFinished()) {
            throw new GameFinishedException("Game is already finished");
        }
        if (!board.contains(tap)) {
            throw new InvalidMoveException(tap + " is outside of the board");
        }
        Set<Position> group = board.findGroup(tap);
        if (group.size() < MIN_GROUP_SIZE) {
            throw new InvalidMoveException(tap + " has no matching neighbors");
        }
        board = board.clearAndRefill(group, generator);
        score += POINTS_PER_TILE * group.size();
        movesLeft--;
        return new MoveResult(List.copyOf(group), board, score, movesLeft, isFinished());
    }

    public boolean isFinished() {
        return movesLeft <= 0;
    }

    public Board board() {
        return board;
    }

    public int score() {
        return score;
    }

    public int movesLeft() {
        return movesLeft;
    }
}
