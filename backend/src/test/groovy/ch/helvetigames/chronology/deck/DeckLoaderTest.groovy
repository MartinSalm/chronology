package ch.helvetigames.chronology.deck

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.ClassPathResource
import spock.lang.Specification

class DeckLoaderTest extends Specification {

    static final String VALID_TEXTS = '''
  title: { fr: "Titre", de: "Titel", it: "Titolo", en: "Title" }
  explanation: { fr: "Texte.", de: "Text.", it: "Testo.", en: "Text." }'''

    def "an event's era comes from its year"() {
        expect:
        Era.of(year) == era

        where:
        year || era
        1799 || Era.BEFORE_1800
        1800 || Era.FROM_1800_TO_1944
        1944 || Era.FROM_1800_TO_1944
        1945 || Era.FROM_1945_TO_1989
        1989 || Era.FROM_1945_TO_1989
        1990 || Era.FROM_1990
    }

    def "loads every field of an event"() {
        when:
        def deck = DeckLoader.load(new ClassPathResource("test-deck.yaml"))
        def oldA = deck.byId("old-a")

        then:
        oldA.year() == 1291
        oldA.month() == 8
        oldA.day() == 1
        oldA.category() == "history"
        oldA.source() == "https://example.org/old-a"
        oldA.title() == [fr: "Ancien A", de: "Alt A", it: "Antico A", en: "Old A"]
        oldA.explanation().en == "Text."
        oldA.era() == Era.BEFORE_1800
        deck.byId("old-b").month() == null
        deck.byId("old-b").day() == null
    }

    def "filters the events of one era"() {
        when:
        def deck = DeckLoader.load(new ClassPathResource("test-deck.yaml"))

        then:
        deck.inEra(Era.FROM_1800_TO_1944)*.id().contains("modern-a")
        deck.inEra(Era.FROM_1800_TO_1944).every { it.era() == Era.FROM_1800_TO_1944 }
        !deck.inEra(Era.BEFORE_1800)*.id().contains("modern-a")
    }

    def "a retired event is never picked again, but rounds that used it still find it"() {
        given:
        def yaml = event("kept", 1500) + event("old", 1600).replace("  year: 1600\n", "  year: 1600\n  retired: true\n")

        when:
        def deck = DeckLoader.load(new ByteArrayResource(yaml.getBytes("UTF-8")))

        then:
        deck.inEra(Era.BEFORE_1800)*.id() == ["kept"]
        deck.byId("old").year() == 1600
    }

    def "an unknown id is refused"() {
        when:
        DeckLoader.load(new ClassPathResource("test-deck.yaml")).byId("nothing")

        then:
        thrown(IllegalArgumentException)
    }

    def "refuses an event that breaks a rule: #rule"() {
        when:
        DeckLoader.load(new ByteArrayResource(yaml.getBytes("UTF-8")))

        then:
        def error = thrown(IllegalStateException)
        error.message.contains("broken")

        where:
        rule                        | yaml
        "id repeated"               | event("broken", 1500) + event("broken", 1600)
        "title language missing"    | "- id: broken\n  year: 1500\n  source: https://example.org\n  title: { fr: \"T\", de: \"T\", it: \"T\" }\n  explanation: { fr: \"T\", de: \"T\", it: \"T\", en: \"T\" }\n"
        "explanation blank"         | "- id: broken\n  year: 1500\n  source: https://example.org\n  title: { fr: \"T\", de: \"T\", it: \"T\", en: \"T\" }\n  explanation: { fr: \"T\", de: \"T\", it: \"T\", en: \" \" }\n"
        "source not https"          | "- id: broken\n  year: 1500\n  source: http://example.org" + VALID_TEXTS + "\n"
        "day without month"         | "- id: broken\n  year: 1500\n  day: 3\n  source: https://example.org" + VALID_TEXTS + "\n"
        "impossible date"           | "- id: broken\n  year: 1500\n  month: 2\n  day: 30\n  source: https://example.org" + VALID_TEXTS + "\n"
        "title with a year"         | titled("broken", 1964, "Expo 1964 in Lausanne")
        "title with a short year"   | titled("broken", 2002, "Expo.02")
        "title with 'yy"            | titled("broken", 1968, "The summer of '68")
        "title too long"            | titled("broken", 1500, "A" * 61)
    }

    private static String event(String id, int year) {
        "- id: $id\n  year: $year\n  source: https://example.org" + VALID_TEXTS + "\n"
    }

    private static String titled(String id, int year, String englishTitle) {
        "- id: $id\n  year: $year\n  source: https://example.org\n" +
                "  title: { fr: \"T\", de: \"T\", it: \"T\", en: \"$englishTitle\" }\n" +
                "  explanation: { fr: \"T\", de: \"T\", it: \"T\", en: \"T\" }\n"
    }

}
