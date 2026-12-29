package ch.helvetigames.chronology.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TryRequest(@NotNull List<Integer> order) {
}
