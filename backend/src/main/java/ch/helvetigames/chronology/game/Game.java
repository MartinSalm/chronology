package ch.helvetigames.chronology.game;

import ch.helvetigames.chronology.round.RoundCard;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * cards are in the order first shown; each try lists shown positions in the order the player put them.
 */
public record Game(UUID id, LocalDate roundDate, List<RoundCard> cards, List<List<Integer>> tries, String nickname) {

	public GameStatus status() {
		boolean solved = !tries.isEmpty() && isRight(tries.getLast()).stream().allMatch(Boolean::booleanValue);
		return solved ? GameStatus.SOLVED : GameStatus.IN_PROGRESS;
	}

	public boolean isSolved() {
		return status() == GameStatus.SOLVED;
	}

	public List<Integer> currentOrder() {
		return tries.isEmpty() ? IntStream.range(0, cards.size()).boxed().toList() : tries.getLast();
	}

	public List<Boolean> lockedPositions() {
		return tries.isEmpty() ? cards.stream().map(card -> false).toList() : isRight(tries.getLast());
	}

	public List<List<Boolean>> tryResults() {
		return tries.stream().map(this::isRight).toList();
	}

	public List<RoundCard> cardsInDateOrder() {
		return IntStream.range(0, cards.size())
				.mapToObj(position -> cards.stream().filter(card -> card.correctPosition() == position).findFirst().orElseThrow())
				.toList();
	}

	private List<Boolean> isRight(List<Integer> order) {
		return IntStream.range(0, order.size())
				.mapToObj(position -> cards.get(order.get(position)).correctPosition() == position)
				.toList();
	}
}
