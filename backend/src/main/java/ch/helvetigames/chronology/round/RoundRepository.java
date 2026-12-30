package ch.helvetigames.chronology.round;

import ch.helvetigames.chronology.deck.Deck;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RoundRepository {

	private final JdbcTemplate jdbcTemplate;
	private final Deck deck;

	public RoundRepository(JdbcTemplate jdbcTemplate, Deck deck) {
		this.jdbcTemplate = jdbcTemplate;
		this.deck = deck;
	}

	public boolean exists(LocalDate date) {
		return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
				"SELECT EXISTS (SELECT 1 FROM round WHERE round_date = ?)", Boolean.class, date));
	}

	@Transactional
	public void save(LocalDate date, List<RoundCard> cards) {
		int insertedRounds = jdbcTemplate.update(
				"INSERT INTO round (round_date) VALUES (?) ON CONFLICT DO NOTHING", date);
		if (insertedRounds == 0) {
			return;
		}
		for (RoundCard card : cards) {
			jdbcTemplate.update(
					"INSERT INTO round_card (round_date, shown_position, event_id, correct_position) VALUES (?, ?, ?, ?)",
					date, card.shownPosition(), card.event().id(), card.correctPosition());
		}
	}

	public List<RoundCard> find(LocalDate date) {
		return jdbcTemplate.query("""
				SELECT shown_position, event_id, correct_position FROM round_card
				WHERE round_date = ? ORDER BY shown_position
				""", (row, rowNumber) -> new RoundCard(
				row.getInt("shown_position"), deck.byId(row.getString("event_id")), row.getInt("correct_position")),
				date);
	}

	public Map<String, LocalDate> lastUsedDates() {
		Map<String, LocalDate> lastUsed = new HashMap<>();
		jdbcTemplate.query("SELECT event_id, MAX(round_date) AS last_used FROM round_card GROUP BY event_id",
				row -> {
					lastUsed.put(row.getString("event_id"), row.getObject("last_used", LocalDate.class));
				});
		return lastUsed;
	}
}
