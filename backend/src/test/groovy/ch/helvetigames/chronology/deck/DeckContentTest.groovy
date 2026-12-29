package ch.helvetigames.chronology.deck

import ch.helvetigames.chronology.round.RoundScheduler
import org.springframework.core.io.ClassPathResource
import spock.lang.Specification

import java.time.LocalDate

class DeckContentTest extends Specification {

    static final int MIN_EVENTS_PER_ERA = 15

    def "the game's deck loads and every era has enough events: #era"() {
        when:
        def deck = DeckLoader.load(new ClassPathResource("deck.yaml"))

        then:
        deck.inEra(era).size() >= MIN_EVENTS_PER_ERA

        where:
        era << Era.values()
    }

    def "the game's deck fills a year of rounds"() {
        given:
        def deck = DeckLoader.load(new ClassPathResource("deck.yaml"))
        def scheduler = new RoundScheduler(null, deck, null, 0)
        Map<String, LocalDate> lastUsed = [:]
        def firstDay = LocalDate.of(2027, 1, 1)

        expect:
        (0..364).each { offset ->
            def date = firstDay.plusDays(offset)
            def cards = scheduler.pick(date, lastUsed)
            assert cards*.event()*.year().unique(false).size() == 5
            cards.each { lastUsed[it.event().id()] = date }
        }
    }

}
