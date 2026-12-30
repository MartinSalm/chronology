package ch.helvetigames.chronology.dto;

import ch.helvetigames.chronology.game.Game;
import ch.helvetigames.chronology.game.GameStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

public record GameResponse(UUID id, LocalDate roundDate, GameStatus status, List<CardResponse> cards,
		List<List<Boolean>> tries, List<RevealResponse> reveal, String nickname) {

	public static GameResponse of(Game game) {
		List<Integer> order = game.currentOrder();
		List<Boolean> locked = game.lockedPositions();
		List<CardResponse> cards = IntStream.range(0, order.size())
				.mapToObj(position -> new CardResponse(
						order.get(position), game.cards().get(order.get(position)).event().title(), locked.get(position)))
				.toList();
		List<RevealResponse> reveal = game.isSolved()
				? game.cardsInDateOrder().stream().map(RevealResponse::of).toList()
				: null;
		return new GameResponse(game.id(), game.roundDate(), game.status(), cards, game.tryResults(), reveal,
				game.nickname());
	}
}
