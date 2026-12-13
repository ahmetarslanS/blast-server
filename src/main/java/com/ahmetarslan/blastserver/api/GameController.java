package com.ahmetarslan.blastserver.api;

import com.ahmetarslan.blastserver.domain.Position;
import com.ahmetarslan.blastserver.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GameResponse create(@Valid @RequestBody CreateGameRequest request) {
        return GameResponse.from(gameService.startGame(request.playerId(),
                request.seed(), request.size(), request.size(), request.moveLimit()));
    }

    @PostMapping("/{id}/moves")
    MoveResponse move(@PathVariable String id, @Valid @RequestBody MoveRequest request) {
        return MoveResponse.from(gameService.play(id, new Position(request.x(), request.y())));
    }
}
