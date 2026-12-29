package ch.helvetigames.chronology.deck;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Configuration
public class DeckLoader {

	private static final List<String> LANGUAGES = List.of("fr", "de", "it", "en");
	private static final int MAX_TITLE_LENGTH = 60;
	private static final Pattern FOUR_DIGITS = Pattern.compile("\\d{4}");

	@Bean
	Deck deck(@Value("${deck.location}") Resource deckFile) {
		return load(deckFile);
	}

	public static Deck load(Resource yaml) {
		List<DeckEvent> events = read(yaml);
		Set<String> ids = new HashSet<>();
		for (DeckEvent event : events) {
			if (!ids.add(event.id())) {
				throw invalid(event, "its id is used twice");
			}
			validate(event);
		}
		return new Deck(events);
	}

	private static List<DeckEvent> read(Resource yaml) {
		try (InputStream input = yaml.getInputStream()) {
			return new YAMLMapper().readValue(input, new TypeReference<List<DeckEvent>>() {
			});
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	private static void validate(DeckEvent event) {
		requireAllLanguages(event, "title", event.title());
		requireAllLanguages(event, "explanation", event.explanation());
		if (event.source() == null || !event.source().startsWith("https://")) {
			throw invalid(event, "its source must be an https:// address");
		}
		if (event.day() != null && event.month() == null) {
			throw invalid(event, "it has a day without a month");
		}
		if (event.month() != null) {
			try {
				LocalDate.of(event.year(), event.month(), event.day() == null ? 1 : event.day());
			} catch (DateTimeException exception) {
				throw invalid(event, "its date doesn't exist");
			}
		}
		String shortYear = String.format("%02d", event.year() % 100);
		for (String title : event.title().values()) {
			if (title.length() > MAX_TITLE_LENGTH) {
				throw invalid(event, "a title is longer than " + MAX_TITLE_LENGTH + " characters");
			}
			if (FOUR_DIGITS.matcher(title).find() || title.contains("." + shortYear) || title.contains("'" + shortYear)) {
				throw invalid(event, "a title gives its year away");
			}
		}
	}

	private static void requireAllLanguages(DeckEvent event, String field, Map<String, String> texts) {
		for (String language : LANGUAGES) {
			if (texts == null || texts.get(language) == null || texts.get(language).isBlank()) {
				throw invalid(event, field + " is missing in " + language);
			}
		}
	}

	private static IllegalStateException invalid(DeckEvent event, String reason) {
		return new IllegalStateException("Event " + event.id() + ": " + reason);
	}
}
