# Blast Server

A server-authoritative backend for a casual match-3 game in the style of Toon Blast.
The client only sends the position it tapped; the server validates the move, applies the
game rules (group popping, gravity, refill), and returns the new board and score.

Built with Java 21 and Spring Boot 4.

## Features

- Seeded, deterministic board generation: the same seed and the same taps always produce the same game
- Group detection with BFS (connected tiles of the same color, minimum group size 2)
- Gravity and refill after each move
- Score (10 points per cleared tile) and a move limit per game
- REST API with Bean Validation
- Error responses in the RFC 9457 `ProblemDetail` format (400 / 404 / 409)
- 40 unit tests for the game engine and the service layer

## Architecture

```
api      → REST controllers, request/response records, exception handler
service  → use cases (start a game, play a move), repository interface
domain   → pure Java game engine: Board, Game, Tile, TileGenerator (no Spring imports)
infra    → repository implementation (in-memory for now, Redis next)
```

The domain layer knows nothing about HTTP or storage. Domain exceptions are translated
into HTTP status codes only in the `api` layer.

## Running

Requirements: Java 21.

```bash
./mvnw spring-boot:run
```

Create a game (`seed`, `size` and `moveLimit` are optional; defaults are a random seed, 8 and 20):

```bash
curl -i -X POST localhost:8080/games \
  -H 'Content-Type: application/json' \
  -d '{"playerId":"ahmet","seed":42}'
```

```json
{"gameId":"112809bd-...","playerId":"ahmet",
 "board":["YRYRGBGY","YRBGGGGY","GBBBBRGG","YBGBRRYG","RGBGRRYG","BYYRYRBB","RGGRBRGB","BRYYGBGR"],
 "score":0,"movesLeft":20,"finished":false}
```

Each string is a row from top to bottom (`R` red, `G` green, `B` blue, `Y` yellow).
`x` is the column and `y` is the row, with `(0, 0)` at the top left.

Play a move:

```bash
curl -i -X POST localhost:8080/games/{gameId}/moves \
  -H 'Content-Type: application/json' \
  -d '{"x":3,"y":1}'
```

The response contains the cleared positions, the new board, the score, the moves left and
whether the game is finished.

An invalid move returns `400`:

```json
{"title":"Bad Request","status":400,"detail":"Position[x=0, y=4] has no matching neighbors"}
```

## Tests

```bash
./mvnw test -Dtest='*Test'
```

This runs the unit tests without Docker. The Spring context test uses Testcontainers and needs Docker.

## Design decisions

- **Server-authoritative:** the client never sends a new board or a score, only a tap. All rules
  run on the server, so a modified client cannot cheat.
- **Seeded randomness:** every game owns its own `Random` created from a seed. This makes games
  reproducible, which helps with tests, debugging and replays.
- **Immutable board, mutable game:** `Board` is an immutable value object; every move returns a
  new board. `Game` is an entity whose state changes only through `play()`.
- **Framework-free domain:** the game engine is plain Java, which keeps it easy to test and
  independent of Spring.
- **Score attack:** refill means the board never runs out of tiles, so a game ends when the move
  limit is reached and the goal is the highest score.

## Known limitations

- Game sessions are stored in memory and are lost on restart (Redis is next on the roadmap).
- There is no authentication: anyone who knows a game id can play it. Ids are random UUIDs, so
  they cannot be guessed, but this is not authorization.
- The client may choose the seed. This is useful for testing but would allow a player to pick a
  known board in a real game.

## Roadmap

- [ ] Redis: game sessions with a TTL, global leaderboard with a sorted set
- [ ] Lives system with lazy regeneration based on an injected `Clock`
- [ ] Special tiles: rocket and bomb with chain reactions
- [ ] Docker Compose (app + Redis) and a GitHub Actions pipeline
- [ ] Integration tests with Testcontainers

## How I used AI

I used Claude Code as a tutor and reviewer, not as the author of the code. A written working
agreement set the rules: I wrote the code myself; Claude asked guiding questions, gave
hints step by step when I was stuck, and reviewed my code with concrete findings that I then
fixed. The core algorithms (BFS group finding, gravity and refill) were written by me without
generated code. A few small boilerplate pieces, such as the exception handler, were provided on
request and reviewed by me. This README was drafted with Claude and edited by me.