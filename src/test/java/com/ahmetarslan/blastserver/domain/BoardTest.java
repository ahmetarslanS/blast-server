package com.ahmetarslan.blastserver.domain;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private final Board board = Board.fromRows("RGB", "BBY");
    private final TileGenerator tileGenerator = new TileGenerator(123);

    @Test
    void fromRowsShouldUseRowCountAsHeightAndRowLengthAsWidth() {
        assertEquals(3, board.width());
        assertEquals(2, board.height());
    }

    @Test
    void tileAtShouldReadColumnXFromRowY() {
        assertEquals(new RegularTile(TileColor.BLUE), board.tileAt(new Position(2, 0)));
    }

    @Test
    void fromRowsShouldRejectRowsOfDifferentLengths() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Board.fromRows("RGB", "RG"));
        assertTrue(exception.getMessage().contains("Row 1"));
    }

    @Test
    void fromRowsShouldRejectUnknownSymbol() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Board.fromRows("RXB"));
        assertTrue(exception.getMessage().contains("'X'"));
    }

    @Test
    void containsShouldAcceptCorners() {
        assertTrue(board.contains(new Position(0, 0)));
        assertTrue(board.contains(new Position(2, 1)));
    }

    @Test
    void containsShouldRejectPositionOutsideBoard() {
        assertAll(
                () -> assertFalse(board.contains(new Position(-1, 0))),
                () -> assertFalse(board.contains(new Position(0, -1))),
                () -> assertFalse(board.contains(new Position(3, 0))),
                () -> assertFalse(board.contains(new Position(0, 2))));
    }

    @Test
    void tileAtShouldRejectPositionOutsideBoard() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> board.tileAt(new Position(3, 0)));
        assertTrue(exception.getMessage().contains("x=3"));
    }

    @Test
    void randomShouldProduceSameBoardForSameSeed() {
        TileGenerator generator = new TileGenerator(123);
        TileGenerator sameSeedGenerator = new TileGenerator(123);
        Board firstBoard = Board.random(5, 3, generator);
        Board secondBoard = Board.random(5, 3, sameSeedGenerator);

        assertEquals(firstBoard, secondBoard);
    }

    @Test
    void randomShouldHaveRequestedSize() {
        Board randomBoard = Board.random(5, 3, tileGenerator);

        assertEquals(5, randomBoard.width());
        assertEquals(3, randomBoard.height());
    }

    @Test
    void randomShouldRejectNonPositiveSize() {
        IllegalArgumentException zeroWidth = assertThrows(IllegalArgumentException.class,
                () -> Board.random(0, 3, tileGenerator));
        assertTrue(zeroWidth.getMessage().contains("positive"));

        IllegalArgumentException negativeHeight = assertThrows(IllegalArgumentException.class,
                () -> Board.random(3, -1, tileGenerator));
        assertTrue(negativeHeight.getMessage().contains("positive"));
    }
}
