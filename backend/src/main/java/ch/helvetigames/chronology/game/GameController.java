package ch.helvetigames.chronology.game;

import ch.helvetigames.chronology.dto.GameResponse;
import ch.helvetigames.chronology.dto.ScoreRequest;
import ch.helvetigames.chronology.dto.TryRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public GameResponse start() {
		return GameResponse.of(gameService.start());
	}

	@GetMapping("/{gameId}")
	public GameResponse find(@PathVariable UUID gameId) {
		return GameResponse.of(gameService.find(gameId));
	}

	@PostMapping("/{gameId}/tries")
	public GameResponse submitTry(@PathVariable UUID gameId, @Valid @RequestBody TryRequest request) {
		return GameResponse.of(gameService.submitTry(gameId, request.order()));
	}

	@PutMapping("/{gameId}/score")
	public GameResponse publishScore(@PathVariable UUID gameId, @Valid @RequestBody ScoreRequest request) {
		return GameResponse.of(gameService.publishScore(gameId, request.nickname(), request.isLutteSuisseChampion()));
	}

}
