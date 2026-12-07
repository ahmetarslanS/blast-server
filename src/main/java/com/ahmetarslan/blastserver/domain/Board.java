package com.ahmetarslan.blastserver.domain;

import java.util.Arrays;

public class Board {
    private final Tile[][] tiles;

    private Board(Tile[][] tiles) {
        validate(tiles);
        this.tiles = copy(tiles);
    }

    public static Board fromRows(String... rows) {
        throw new UnsupportedOperationException();
    }

    public static Board random(int width, int height, TileGenerator tileGenerator) {
        throw new UnsupportedOperationException();
    }

    private static void validate(Tile[][] tiles) {
        if (tiles.length == 0) {
            throw new IllegalArgumentException("Tiles must have at least one row");
        }
        int width = tiles[0].length;
        if (width == 0) {
            throw new IllegalArgumentException("Tiles must have at least one column");
        }
        for (int y = 0; y < tiles.length; y++) {
            Tile[] row = tiles[y];
            if (row == null) {
                throw new IllegalArgumentException("Row " + y + " is null");
            }
            if (row.length != width) {
                throw new IllegalArgumentException("Row " + y + " has width " + row.length+ ", expected " + width);
            }
            for (int x = 0; x < row.length; x++) {
                if (row[x] == null) {
                    throw new IllegalArgumentException("Tile at (x=" + x + ", y=" + y + ") is null");
                }
            }
        }
    }

    private static Tile[][] copy(Tile[][] tiles) {
        int height = tiles.length;
        Tile[][] result = new Tile[height][];
        for (int y = 0; y < height; y++) {
            result[y] = Arrays.copyOf(tiles[y], tiles[y].length);
        }
        return result;
    }

    public int width() {
        return tiles[0].length;
    }

    public int height() {
        return tiles.length;
    }
}