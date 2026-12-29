package ch.helvetigames.chronology.deck

import org.springframework.core.io.ClassPathResource
import spock.lang.Specification

class DeckContentTest extends Specification {

    static final int MIN_EVENTS_PER_ERA = 1

    def "the game's deck loads and every era has enough events: #era"() {
        when:
        def deck = DeckLoader.load(new ClassPathResource("deck.yaml"))

        then:
        deck.inEra(era).size() >= MIN_EVENTS_PER_ERA

        where:
        era << Era.values()
    }

}
