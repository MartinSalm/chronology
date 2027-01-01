package ch.helvetigames.chronology.leaderboard;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class LeaderboardRepository {

	private static final String BEST_GAMES_QUERY = """
			SELECT game.nickname,
			       game.lutte_suisse_champion,
			       COUNT(*) AS tries,
			       EXTRACT(EPOCH FROM MAX(game_try.tried_at) - game.started_at)::BIGINT AS duration_seconds
			FROM game
			JOIN game_try ON game_try.game_id = game.id
			WHERE game.round_date = ? AND game.nickname IS NOT NULL
			GROUP BY game.id
			ORDER BY tries, MAX(game_try.tried_at) - game.started_at
			LIMIT ?
			""";

	private final JdbcTemplate jdbcTemplate;

	public LeaderboardRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<LeaderboardEntry> findBest(LocalDate roundDate, int limit) {
		return jdbcTemplate.query(BEST_GAMES_QUERY, (row, rowNumber) -> new LeaderboardEntry(
				row.getString("nickname"),
				row.getInt("tries"),
				row.getLong("duration_seconds"),
				row.getBoolean("lutte_suisse_champion")), roundDate, limit);
	}
}
