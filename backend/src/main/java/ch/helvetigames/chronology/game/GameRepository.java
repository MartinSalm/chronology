package ch.helvetigames.chronology.game;

import ch.helvetigames.chronology.round.RoundRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GameRepository {

	private static final String SELECT_GAME = "SELECT id, round_date, nickname FROM game WHERE id = ?";

	private final JdbcTemplate jdbcTemplate;
	private final RoundRepository roundRepository;

	public GameRepository(JdbcTemplate jdbcTemplate, RoundRepository roundRepository) {
		this.jdbcTemplate = jdbcTemplate;
		this.roundRepository = roundRepository;
	}

	public void create(UUID gameId, LocalDate roundDate, Instant startedAt) {
		jdbcTemplate.update("INSERT INTO game (id, round_date, started_at) VALUES (?, ?, ?)",
				gameId, roundDate, Timestamp.from(startedAt));
	}

	public Optional<Game> findById(UUID gameId) {
		return find(SELECT_GAME, gameId);
	}

	public Optional<Game> findByIdForUpdate(UUID gameId) {
		return find(SELECT_GAME + " FOR UPDATE", gameId);
	}

	public void addTry(UUID gameId, int number, List<Integer> cardOrder, Instant triedAt) {
		jdbcTemplate.update(connection -> {
			PreparedStatement statement = connection.prepareStatement(
					"INSERT INTO game_try (game_id, number, card_order, tried_at) VALUES (?, ?, ?, ?)");
			statement.setObject(1, gameId);
			statement.setInt(2, number);
			statement.setArray(3, connection.createArrayOf("int2", cardOrder.toArray()));
			statement.setTimestamp(4, Timestamp.from(triedAt));
			return statement;
		});
	}

	public boolean isNicknameTaken(LocalDate roundDate, String nickname) {
		return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
				"SELECT EXISTS (SELECT 1 FROM game WHERE round_date = ? AND LOWER(nickname) = LOWER(?))",
				Boolean.class, roundDate, nickname));
	}

	public void saveNickname(UUID gameId, String nickname, boolean lutteSuisseChampion) {
		jdbcTemplate.update("UPDATE game SET nickname = ?, lutte_suisse_champion = ? WHERE id = ?",
				nickname, lutteSuisseChampion, gameId);
	}

	private Optional<Game> find(String gameQuery, UUID gameId) {
		return jdbcTemplate.query(gameQuery, (row, rowNumber) -> {
					LocalDate roundDate = row.getObject("round_date", LocalDate.class);
					return new Game(gameId, roundDate, roundRepository.find(roundDate), findTries(gameId),
							row.getString("nickname"));
				}, gameId)
				.stream()
				.findFirst();
	}

	private List<List<Integer>> findTries(UUID gameId) {
		return jdbcTemplate.query("SELECT card_order FROM game_try WHERE game_id = ? ORDER BY number",
				(row, rowNumber) -> Arrays.stream((Object[]) row.getArray("card_order").getArray())
						.map(position -> ((Number) position).intValue())
						.toList(),
				gameId);
	}
}
