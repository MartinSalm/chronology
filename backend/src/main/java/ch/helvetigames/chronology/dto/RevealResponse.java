package ch.helvetigames.chronology.dto;

import ch.helvetigames.chronology.round.RoundCard;

import java.util.Map;

public record RevealResponse(int card, int year, Integer month, Integer day, Map<String, String> title,
		Map<String, String> explanation, String source) {

	public static RevealResponse of(RoundCard card) {
		return new RevealResponse(card.shownPosition(), card.event().year(), card.event().month(), card.event().day(),
				card.event().title(), card.event().explanation(), card.event().source());
	}
}
