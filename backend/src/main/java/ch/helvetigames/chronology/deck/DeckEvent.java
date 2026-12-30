package ch.helvetigames.chronology.deck;

import java.time.LocalDate;
import java.util.Map;

public record DeckEvent(
		String id,
		int year,
		Integer month,
		Integer day,
		String category,
		String source,
		Map<String, String> title,
		Map<String, String> explanation,
		Boolean retired) {

	public boolean isRetired() {
		return Boolean.TRUE.equals(retired);
	}

	public Era era() {
		return Era.of(year);
	}

	public LocalDate sortDate() {
		return LocalDate.of(year, month == null ? 1 : month, day == null ? 1 : day);
	}
}
