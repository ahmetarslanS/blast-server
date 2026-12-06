package com.ahmetarslan.blastserver.domain;

public sealed interface Tile permits RegularTile, Bomb, Rocket {
}
