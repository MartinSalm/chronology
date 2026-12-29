package ch.helvetigames.chronology.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ScoreRequest(@NotBlank @Size(max = 20) String nickname) {
}
