package ch.helvetigames.chronology.round;

import ch.helvetigames.chronology.deck.Deck;
import ch.helvetigames.chronology.deck.DeckEvent;
import ch.helvetigames.chronology.deck.Era;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

@Service
public class RoundScheduler {

	private static final int MAIN_ERA_CARDS = 3;
	// Not seeded: a seed anyone can compute would give the order away. The stored order is what everyone sees.
	private static final SecureRandom RANDOM = new SecureRandom();

	private final RoundRepository roundRepository;
	private final Deck deck;
	private final Clock clock;
	private final int daysAhead;

	public RoundScheduler(RoundRepository roundRepository, Deck deck, Clock clock,
			@Value("${round.days-ahead}") int daysAhead) {
		this.roundRepository = roundRepository;
		this.deck = deck;
		this.clock = clock;
		this.daysAhead = daysAhead;
	}

	public void scheduleUpcoming() {
		LocalDate today = LocalDate.now(clock);
		for (int dayOffset = 0; dayOffset <= daysAhead; dayOffset++) {
			LocalDate date = today.plusDays(dayOffset);
			if (!roundRepository.exists(date)) {
				roundRepository.save(date, pick(date, roundRepository.lastUsedDates()));
			}
		}
	}

	List<RoundCard> pick(LocalDate date, Map<String, LocalDate> lastUsed) {
		List<DeckEvent> picked = new ArrayList<>();
		Set<Integer> takenYears = new HashSet<>();
		List<Era> eras = erasOf(date);
		pickFromEra(eras.getFirst(), MAIN_ERA_CARDS, date, lastUsed, picked, takenYears);
		pickFromEra(eras.get(1), 1, date, lastUsed, picked, takenYears);
		pickFromEra(eras.get(2), 1, date, lastUsed, picked, takenYears);
		return shuffle(picked);
	}

	// Main era first: it rotates with the day; the two others are the remaining eras minus one, also rotating.
	private static List<Era> erasOf(LocalDate date) {
		long epochDay = date.toEpochDay();
		List<Era> eras = new ArrayList<>(List.of(Era.values()));
		Era mainEra = eras.remove((int) Math.floorMod(epochDay, eras.size()));
		eras.remove((int) Math.floorMod(Math.floorDiv(epochDay, Era.values().length), eras.size()));
		eras.addFirst(mainEra);
		return eras;
	}

	private void pickFromEra(Era era, int count, LocalDate date, Map<String, LocalDate> lastUsed,
			List<DeckEvent> picked, Set<Integer> takenYears) {
		Comparator<DeckEvent> leastRecentlyUsed = Comparator
				.comparing((DeckEvent event) -> lastUsed.get(event.id()), Comparator.nullsFirst(Comparator.naturalOrder()))
				.thenComparing(event -> Objects.hash(date, event.id()));
		List<DeckEvent> candidates = deck.inEra(era).stream().sorted(leastRecentlyUsed).toList();
		int pickedInEra = 0;
		for (DeckEvent candidate : candidates) {
			if (pickedInEra == count) {
				break;
			}
			if (takenYears.add(candidate.year())) {
				picked.add(candidate);
				pickedInEra++;
			}
		}
		if (pickedInEra < count) {
			throw new IllegalStateException("Not enough events in " + era + " for " + date);
		}
	}

	private static List<RoundCard> shuffle(List<DeckEvent> events) {
		List<DeckEvent> correctOrder = events.stream().sorted(Comparator.comparing(DeckEvent::sortDate)).toList();
		List<DeckEvent> shownOrder = new ArrayList<>(correctOrder);
		while (shownOrder.equals(correctOrder)) {
			Collections.shuffle(shownOrder, RANDOM);
		}
		return IntStream.range(0, shownOrder.size())
				.mapToObj(position -> new RoundCard(
						position, shownOrder.get(position), correctOrder.indexOf(shownOrder.get(position))))
				.toList();
	}
}
