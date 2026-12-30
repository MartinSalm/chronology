package ch.helvetigames.chronology.round

import ch.helvetigames.chronology.IntegrationSpecification
import ch.helvetigames.chronology.deck.Deck
import ch.helvetigames.chronology.deck.DeckEvent
import ch.helvetigames.chronology.deck.DeckLoader
import ch.helvetigames.chronology.deck.Era
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.ClassPathResource

import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

class RoundSchedulerTest extends IntegrationSpecification {

    static final ZoneId SWISS_ZONE = ZoneId.of("Europe/Zurich")
    static final LocalDate TODAY = LocalDate.of(2027, 1, 4)
    static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(SWISS_ZONE).toInstant(), SWISS_ZONE)
    static final Deck TEST_DECK = DeckLoader.load(new ClassPathResource("test-deck.yaml"))

    @Autowired
    RoundRepository roundRepository

    RoundScheduler scheduler(Deck deck = TEST_DECK, int daysAhead = 7) {
        new RoundScheduler(roundRepository, deck, CLOCK, daysAhead)
    }

    def "a day has 3 cards from its main era and 1 from two other eras"() {
        expect:
        (0..7).each { offset ->
            def date = TODAY.plusDays(offset)
            def cards = scheduler().pick(date, [:])
            def countsByEra = cards.countBy { it.event().era() }
            assert cards.size() == 5
            assert countsByEra.values().sort() == [1, 1, 3]
            assert countsByEra[Era.values()[Math.floorMod(date.toEpochDay(), 4)]] == 3
        }
    }

    def "the era of the 3 cards changes every day"() {
        when:
        def mainEras = (0..3).collect { offset ->
            scheduler().pick(TODAY.plusDays(offset), [:]).countBy { it.event().era() }.find { it.value == 3 }.key
        }

        then:
        mainEras as Set == Era.values() as Set
    }

    def "never two events of the same year in a day"() {
        expect:
        (0..20).each { offset ->
            def years = scheduler().pick(TODAY.plusDays(offset), [:])*.event()*.year()
            assert years.unique(false).size() == 5
        }
    }

    def "prefers events not used recently"() {
        given:
        def date = mainEraDate(Era.BEFORE_1800)
        def usedYesterday = [("old-a"): date.minusDays(1), ("old-b"): date.minusDays(1)]

        when:
        def ids = scheduler().pick(date, usedYesterday)*.event()*.id()

        then:
        !ids.contains("old-a")
        !ids.contains("old-b")
    }

    def "the first order is shuffled and never already correct"() {
        expect:
        (0..20).each { offset ->
            def date = TODAY.plusDays(offset)
            def first = scheduler().pick(date, [:])
            assert first*.shownPosition() == [0, 1, 2, 3, 4]
            assert first*.correctPosition() != [0, 1, 2, 3, 4]
            assert first*.correctPosition().sort() == [0, 1, 2, 3, 4]
            def eventsInCorrectOrder = first.sort(false) { it.correctPosition() }*.event()
            assert eventsInCorrectOrder*.sortDate() == eventsInCorrectOrder*.sortDate().sort(false)
        }
    }

    def "the first order can't be worked out from the date"() {
        when:
        def shuffles = (1..20).collect { scheduler().pick(TODAY, [:])*.correctPosition() } as Set

        then:
        shuffles.size() > 1
    }

    def "schedules today and the coming days, and a second run changes nothing"() {
        when:
        scheduler().scheduleUpcoming()
        def firstRun = roundCards()
        scheduler().scheduleUpcoming()

        then:
        jdbcTemplate.queryForObject("SELECT COUNT(*) FROM round", Integer) == 8
        jdbcTemplate.queryForObject("SELECT MIN(round_date) FROM round", LocalDate) == TODAY
        roundCards() == firstRun
        roundRepository.find(TODAY)*.shownPosition() == [0, 1, 2, 3, 4]
    }

    def "uses every event over the week instead of repeating the same ones"() {
        when:
        scheduler().scheduleUpcoming()

        then:
        def usedIds = (0..7).collectMany { roundRepository.find(TODAY.plusDays(it))*.event()*.id() } as Set
        usedIds == TEST_DECK.events()*.id() as Set
    }

    def "stops with the date and the era when the deck can't fill a day"() {
        given:
        def smallDeck = new Deck(TEST_DECK.events().findAll { it.era() != Era.FROM_1990 || it.id() in ["recent-a", "recent-b"] })
        def date = mainEraDate(Era.FROM_1990)

        when:
        scheduler(smallDeck).pick(date, [:])

        then:
        def error = thrown(IllegalStateException)
        error.message.contains(date.toString())
        error.message.contains("FROM_1990")
    }

    private static LocalDate mainEraDate(Era era) {
        (0..3).collect { TODAY.plusDays(it) }.find { Math.floorMod(it.toEpochDay(), 4) == era.ordinal() }
    }

    private List<Map> roundCards() {
        jdbcTemplate.queryForList("SELECT * FROM round_card ORDER BY round_date, shown_position")
    }

}
