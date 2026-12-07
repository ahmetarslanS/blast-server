package com.ahmetarslan.blastserver.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class TileGeneratorTest {
    private final TileGenerator tileGenerator = new TileGenerator(123);
    private final TileGenerator sameSeedGenerator = new TileGenerator(123);
    private final TileGenerator differentSeedGenerator = new TileGenerator(111);

    @Test
    void sameSeedShouldProduceSameSequence() {
        List<Tile> firstGeneratorTiles = draw(tileGenerator, 20);
        List<Tile> secondGeneratorTiles = draw(sameSeedGenerator, 20);

        assertEquals(firstGeneratorTiles, secondGeneratorTiles);
    }

    @Test
    void differentSeedsShouldProduceDifferentSequences() {
        List<Tile> tiles = draw(tileGenerator, 20);
        List<Tile> differentSeedTiles = draw(differentSeedGenerator, 20);

        assertNotEquals(tiles, differentSeedTiles);
    }

    @Test
    void seedsShouldBeExposed() {
        long seed = new TileGenerator(42).seed();
        assertEquals(42, seed);
    }

    @Test
    void nextTileShouldEventuallyProduceEveryColor() {
        Set<Tile> tileSet = new HashSet<>(draw(tileGenerator, 1000));

        assertEquals(TileColor.values().length, tileSet.size());
    }

    private static List<Tile> draw(TileGenerator generator, int count) {
        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            tiles.add(generator.nextTile());
        }
        return tiles;
    }
}
