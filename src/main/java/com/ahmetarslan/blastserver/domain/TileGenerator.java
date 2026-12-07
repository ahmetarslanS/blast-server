package com.ahmetarslan.blastserver.domain;

import java.util.Random;

public class TileGenerator {
    private final long seed;
    private final Random random;

    public TileGenerator(long seed) {
        this.seed = seed;
        this.random = new Random(seed);
    }

    public long seed() {
        return this.seed;
    }

    public Tile nextTile() {
        TileColor[] tileColors = TileColor.values();
        return new RegularTile(tileColors[random.nextInt(tileColors.length)]);
    }
}
