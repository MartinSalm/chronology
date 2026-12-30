package ch.helvetigames.chronology.round;

import ch.helvetigames.chronology.deck.DeckEvent;

public record RoundCard(int shownPosition, DeckEvent event, int correctPosition) {
}
