package ch.helvetigames.chronology.dto;

import java.util.Map;

public record CardResponse(int card, Map<String, String> title, boolean locked) {
}
