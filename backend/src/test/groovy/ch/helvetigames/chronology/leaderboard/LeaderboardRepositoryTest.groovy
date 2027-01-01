package ch.helvetigames.chronology.leaderboard

import ch.helvetigames.chronology.IntegrationSpecification
import ch.helvetigames.chronology.game.GameRepository
import org.springframework.beans.factory.annotation.Autowired

import java.time.Instant
import java.time.LocalDate

class LeaderboardRepositoryTest extends IntegrationSpecification {

    static final LocalDate DATE = LocalDate.of(2027, 1, 4)
    static final Instant START = Instant.parse("2027-01-04T08:00:00Z")

    @Autowired
    GameRepository gameRepository

    @Autowired
    LeaderboardRepository leaderboardRepository

    def "ranks games by tries then time, for the day only"() {
        given:
        scheduleRound(DATE)
        scheduleRound(DATE.plusDays(1))
        playGame(DATE, "Slow", 1, 90)
        playGame(DATE, "Three tries", 3, 10)
        playGame(DATE, "Fast", 1, 20)
        playGame(DATE, null, 1, 5)
        playGame(DATE.plusDays(1), "Tomorrow", 1, 5)

        expect:
        leaderboardRepository.findBest(DATE, 10) == [
                new LeaderboardEntry("Fast", 1, 20, false),
                new LeaderboardEntry("Slow", 1, 90, false),
                new LeaderboardEntry("Three tries", 3, 10, false)]
        leaderboardRepository.findBest(DATE, 1)*.nickname() == ["Fast"]
    }

    def "marks the players who won Lutte suisse"() {
        given:
        scheduleRound(DATE)
        playGame(DATE, "Heidi", 1, 20, true)
        playGame(DATE, "Peter", 1, 30)

        expect:
        leaderboardRepository.findBest(DATE, 10)*.lutteSuisseChampion() == [true, false]
    }

    private void playGame(LocalDate date, String nickname, int tries, long durationSeconds, boolean lutteSuisseChampion = false) {
        UUID gameId = UUID.randomUUID()
        gameRepository.create(gameId, date, START)
        (1..tries).each { number ->
            gameRepository.addTry(gameId, number, number == tries ? SOLUTION : [0, 1, 2, 3, 4], START.plusSeconds(durationSeconds))
        }
        if (nickname != null) {
            gameRepository.saveNickname(gameId, nickname, lutteSuisseChampion)
        }
    }

}
