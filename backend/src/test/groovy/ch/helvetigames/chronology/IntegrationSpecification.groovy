package ch.helvetigames.chronology

import ch.helvetigames.chronology.deck.Deck
import ch.helvetigames.chronology.round.RoundCard
import ch.helvetigames.chronology.round.RoundRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.annotation.Transactional
import spock.lang.Specification

import java.time.LocalDate

@Import(TestcontainersConfiguration)
@SpringBootTest(properties = "deck.location=classpath:test-deck.yaml")
@AutoConfigureMockMvc
@Transactional
abstract class IntegrationSpecification extends Specification {

    @Autowired
    JdbcTemplate jdbcTemplate

    @Autowired
    Deck deck

    @Autowired
    RoundRepository roundRepository

    static final List<String> SHOWN_EVENTS = ["recent-b", "old-a", "postwar-a", "recent-a", "modern-a"]
    static final List<Integer> SOLUTION = [1, 4, 2, 3, 0]

    // Shown as 2002, 1291, 1959, 1992, 1848: SOLUTION lists the shown positions in date order.
    void scheduleRound(LocalDate date) {
        def correctPositions = [4, 0, 2, 3, 1]
        roundRepository.save(date, (0..4).collect {
            new RoundCard(it, deck.byId(SHOWN_EVENTS[it]), correctPositions[it])
        })
    }

}
