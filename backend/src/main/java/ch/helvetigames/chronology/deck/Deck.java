package ch.helvetigames.chronology.deck;

import java.util.List;

public class Deck {

	private final List<DeckEvent> events;

	public Deck(List<DeckEvent> events) {
		this.events = List.copyOf(events);
	}

	public List<DeckEvent> events() {
		return events;
	}

	public List<DeckEvent> inEra(Era era) {
		return events.stream().filter(event -> event.era() == era && !event.isRetired()).toList();
	}

	public DeckEvent byId(String id) {
		return events.stream()
				.filter(event -> event.id().equals(id))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Unknown event: " + id));
	}
}
