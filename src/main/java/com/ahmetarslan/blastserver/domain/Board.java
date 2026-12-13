package com.ahmetarslan.blastserver.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class Board {
    private final Tile[][] tiles;

    private Board(Tile[][] tiles) {
        validate(tiles);
        this.tiles = copy(tiles);
    }

    public static Board fromRows(String... rows) {
        Tile[][] grid = new Tile[rows.length][];
        for (int y = 0; y < rows.length; y++) {
            String line = rows[y];
            grid[y] = new Tile[line.length()];
            for (int x = 0; x < line.length(); x++) {
                grid[y][x] = toTile(line.charAt(x));
            }
        }
        return new Board(grid);
    }

    public static Board random(int width, int height, TileGenerator tileGenerator) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board size must be positive, got " + width + "x" + height);
        }
        Tile[][] grid = new Tile[height][];
        for (int y = 0; y < height; y++) {
            Tile[] row = new Tile[width];
            for (int x = 0; x < width; x++) {
                row[x] = tileGenerator.nextTile();
            }
            grid[y] = row;
        }
        return new Board(grid);
    }

    public int width() {
        return tiles[0].length;
    }

    public int height() {
        return tiles.length;
    }

    public Tile tileAt(Position position) {
        if (!contains(position)) {
            throw new IllegalArgumentException(position + " is outside " + width() + "x" + height() + " board");
        }
        return tiles[position.y()][position.x()];
    }

    public boolean contains(Position position) {
        int x = position.x();
        int y = position.y();
        return x >= 0 && x < width() && y >= 0 && y < height();
    }

    public List<String> rows() {
        List<String> rows = new ArrayList<>();

        for (int y = 0; y < height(); y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < width(); x++) {
                row.append(toSymbol(tileAt(new Position(x, y))));
            }
            rows.add(row.toString());
        }
        return List.copyOf(rows);
    }

    Set<Position> findGroup(Position start) {
        if (!(tileAt(start) instanceof RegularTile(TileColor startColor))) {
            throw new IllegalArgumentException("Start tile must be regular tile");
        }
        Queue<Position> queue = new ArrayDeque<>();
        queue.add(start);
        Set<Position> visited = new LinkedHashSet<>();
        visited.add(start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            List<Position> neighbors = current.neighbors();
            for (Position neighbor : neighbors) {
                if (contains(neighbor) && tileAt(neighbor) instanceof RegularTile(TileColor color)
                        && color == startColor && visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return visited;
    }

    Board clearAndRefill(Set<Position> cleared, TileGenerator generator) {
        for (Position position : cleared) {
            if (!contains(position)) {
                throw new IllegalArgumentException(position + " is outside " + width() + "x" + height() + " board");
            }
        }
        Tile[][] grid = copy(tiles);
        clear(grid, cleared);
        for (int x = 0; x < grid[0].length; x++) {
            applyGravity(grid, x);
        }
        refill(grid, generator);
        return new Board(grid);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return Arrays.deepEquals(this.tiles, other.tiles);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(tiles);
    }

    @Override
    public String toString() {
        return String.join("/", rows());
    }

    private static void validate(Tile[][] tiles) {
        if (tiles.length == 0) {
            throw new IllegalArgumentException("Board must have at least one row");
        }
        int width = tiles[0].length;
        if (width == 0) {
            throw new IllegalArgumentException("Board must have at least one column");
        }
        for (int y = 0; y < tiles.length; y++) {
            Tile[] row = tiles[y];
            if (row == null) {
                throw new IllegalArgumentException("Row " + y + " is null");
            }
            if (row.length != width) {
                throw new IllegalArgumentException("Row " + y + " has width " + row.length + ", expected " + width);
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
            result[y] = tiles[y].clone();
        }
        return result;
    }

    private static Tile toTile(char c) {
        return switch (c) {
            case 'R' -> new RegularTile(TileColor.RED);
            case 'G' -> new RegularTile(TileColor.GREEN);
            case 'B' -> new RegularTile(TileColor.BLUE);
            case 'Y' -> new RegularTile(TileColor.YELLOW);
            default -> throw new IllegalArgumentException("Invalid tile symbol: '" + c + "'");
        };
    }

    private static void clear(Tile[][] grid, Set<Position> cleared) {
        for (Position position : cleared) {
            grid[position.y()][position.x()] = null;
        }
    }

    private static void applyGravity(Tile[][] grid, int x) {
        int height = grid.length;
        int write = height - 1;

        for (int read = height - 1; read >= 0; read--) {
            if (grid[read][x] != null) {
                grid[write][x] = grid[read][x];
                if (read != write) {
                    grid[read][x] = null;
                }
                write--;
            }
        }
    }

    private static void refill(Tile[][] grid, TileGenerator generator) {
        for (int y = grid.length - 1; y >= 0; y--) {
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == null) {
                    grid[y][x] = generator.nextTile();
                }
            }
        }
    }

    private static char toSymbol(Tile tile) {
        return switch (tile) {
            case RegularTile(TileColor color) -> switch (color) {
                case RED -> 'R';
                case GREEN -> 'G';
                case BLUE -> 'B';
                case YELLOW -> 'Y';
            };
            case Rocket rocket -> rocket.orientation() == Orientation.HORIZONTAL ? '-' : '|';
            case Bomb bomb -> '*';
        };
    }
}
