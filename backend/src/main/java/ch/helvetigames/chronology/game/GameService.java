package ch.helvetigames.chronology.game;

import ch.helvetigames.chronology.exception.GameNotFoundException;
import ch.helvetigames.chronology.exception.GameRuleException;
import ch.helvetigames.chronology.exception.InvalidTryException;
import ch.helvetigames.chronology.exception.NicknameTakenException;
import ch.helvetigames.chronology.exception.RoundNotFoundException;
import ch.helvetigames.chronology.round.RoundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class GameService {

	private final GameRepository gameRepository;
	private final RoundRepository roundRepository;
	private final Clock clock;

	public GameService(GameRepository gameRepository, RoundRepository roundRepository, Clock clock) {
		this.gameRepository = gameRepository;
		this.roundRepository = roundRepository;
		this.clock = clock;
	}

	@Transactional
	public Game start() {
		LocalDate today = LocalDate.now(clock);
		if (!roundRepository.exists(today)) {
			throw new RoundNotFoundException(today);
		}
		UUID gameId = UUID.randomUUID();
		gameRepository.create(gameId, today, clock.instant());
		return find(gameId);
	}

	public Game find(UUID gameId) {
		return gameRepository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
	}

	@Transactional
	public Game submitTry(UUID gameId, List<Integer> order) {
		Game game = findForUpdate(gameId);
		if (game.isSolved()) {
			throw new GameRuleException("The round is already solved");
		}
		requireAllCardsOnce(game, order);
		requireLockedCardsInPlace(game, order);
		gameRepository.addTry(gameId, game.tries().size() + 1, order, clock.instant());
		return find(gameId);
	}

	@Transactional
	public Game publishScore(UUID gameId, String nickname, boolean lutteSuisseChampion) {
		Game game = findForUpdate(gameId);
		if (!game.isSolved()) {
			throw new GameRuleException("Only a solved round enters the leaderboard");
		}
		if (game.nickname() != null) {
			throw new GameRuleException("The score is already published");
		}
		String strippedNickname = nickname.strip();
		if (gameRepository.isNicknameTaken(game.roundDate(), strippedNickname)) {
			throw new NicknameTakenException(strippedNickname);
		}
		gameRepository.saveNickname(gameId, strippedNickname, lutteSuisseChampion);
		return find(gameId);
	}

	private static void requireAllCardsOnce(Game game, List<Integer> order) {
		int cardCount = game.cards().size();
		boolean everyCardOnce = order.size() == cardCount
				&& order.stream().allMatch(card -> card != null && card >= 0 && card < cardCount)
				&& new HashSet<>(order).size() == cardCount;
		if (!everyCardOnce) {
			throw new InvalidTryException("A try must list each of the " + cardCount + " cards once");
		}
	}

	private static void requireLockedCardsInPlace(Game game, List<Integer> order) {
		List<Integer> currentOrder = game.currentOrder();
		List<Boolean> locked = game.lockedPositions();
		for (int position = 0; position < order.size(); position++) {
			if (locked.get(position) && !order.get(position).equals(currentOrder.get(position))) {
				throw new InvalidTryException("A locked card can't move");
			}
		}
	}

	private Game findForUpdate(UUID gameId) {
		return gameRepository.findByIdForUpdate(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
	}
}
