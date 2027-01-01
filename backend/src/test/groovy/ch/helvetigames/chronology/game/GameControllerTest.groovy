package ch.helvetigames.chronology.game

import ch.helvetigames.chronology.IntegrationSpecification
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder

import java.nio.charset.StandardCharsets
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put

class GameControllerTest extends IntegrationSpecification {

    static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Zurich"))
    static final List<String> HIDDEN_KEYS = ["year", "month", "day", "explanation", "source", "event", "eventId", "correctPosition"]

    @Autowired
    MockMvc mockMvc

    def setup() {
        scheduleRound(TODAY)
    }

    def "starts a game without giving the order away"() {
        when:
        Map game = startGame()

        then:
        game.status == "IN_PROGRESS"
        game.roundDate == TODAY.toString()
        game.cards*.card == [0, 1, 2, 3, 4]
        game.cards*.title*.en == SHOWN_EVENTS.collect { deck.byId(it).title().en }
        game.cards.every { !it.locked }
        game.tries == []
        game.reveal == null
        doesNotGiveTheOrderAway(game)
    }

    def "returns 503 when no round is scheduled today"() {
        given:
        jdbcTemplate.update("DELETE FROM round_card")
        jdbcTemplate.update("DELETE FROM round")

        expect:
        perform(post("/api/games")).status == 503
    }

    def "returns 404 for an unknown game"() {
        expect:
        perform(get("/api/games/${UUID.randomUUID()}")).status == 404
    }

    def "a try locks the cards in the right place"() {
        given:
        Map game = startGame()

        when:
        Map updatedGame = json(submitTry(game.id, [0, 1, 2, 3, 4]))

        then:
        updatedGame.status == "IN_PROGRESS"
        updatedGame.tries == [[false, false, true, true, false]]
        updatedGame.cards*.card == [0, 1, 2, 3, 4]
        updatedGame.cards*.locked == [false, false, true, true, false]
        doesNotGiveTheOrderAway(updatedGame)
    }

    def "cards come back in the order of the last try"() {
        given:
        Map game = startGame()

        when:
        submitTry(game.id, [4, 0, 2, 3, 1])
        Map reloadedGame = json(perform(get("/api/games/${game.id}")))

        then:
        reloadedGame.cards*.card == [4, 0, 2, 3, 1]
        reloadedGame.cards*.locked == [false, false, true, true, false]
    }

    def "rejects an order that isn't the 5 cards: #order"() {
        given:
        Map game = startGame()

        when:
        def response = submitTry(game.id, order)

        then:
        response.status == 400
        json(perform(get("/api/games/${game.id}"))).tries == []

        where:
        order << [[0, 1, 2, 3], [0, 0, 1, 2, 3], [0, 1, 2, 3, 5], [0, 1, 2, 3, 4, 0], null]
    }

    def "rejects moving a locked card"() {
        given:
        Map game = startGame()
        submitTry(game.id, [0, 1, 2, 3, 4])

        when:
        def response = submitTry(game.id, [2, 1, 0, 3, 4])

        then:
        response.status == 400
        json(perform(get("/api/games/${game.id}"))).tries.size() == 1
    }

    def "solving reveals dates, explanations and sources in date order"() {
        given:
        Map game = startGame()
        submitTry(game.id, [0, 1, 2, 3, 4])

        when:
        Map solvedGame = json(submitTry(game.id, SOLUTION))

        then:
        solvedGame.status == "SOLVED"
        solvedGame.tries.size() == 2
        solvedGame.tries[1] == [true] * 5
        solvedGame.cards.every { it.locked }
        solvedGame.reveal*.card == SOLUTION
        solvedGame.reveal*.year == [1291, 1848, 1959, 1992, 2002]
        solvedGame.reveal[0].month == 8
        solvedGame.reveal[0].day == 1
        solvedGame.reveal[1].month == 9
        solvedGame.reveal[1].day == null
        solvedGame.reveal.every { it.source.startsWith("https://") && it.explanation.fr && it.title.de }
    }

    def "a try on a solved game is refused"() {
        given:
        Map game = startGame()
        submitTry(game.id, SOLUTION)

        expect:
        submitTry(game.id, SOLUTION).status == 409
    }

    def "a game started yesterday still plays yesterday's round after midnight"() {
        given:
        def yesterday = TODAY.minusDays(1)
        scheduleRound(yesterday)
        def gameId = UUID.randomUUID()
        jdbcTemplate.update("INSERT INTO game (id, round_date, started_at) VALUES (?, ?, ?)",
                gameId, yesterday, Timestamp.from(Instant.now().minusSeconds(3600)))

        when:
        Map solvedGame = json(submitTry(gameId, SOLUTION))

        then:
        solvedGame.roundDate == yesterday.toString()
        solvedGame.status == "SOLVED"
    }

    def "tries are numbered without gaps"() {
        given:
        Map game = startGame()

        when:
        submitTry(game.id, [0, 1, 2, 3, 4])
        submitTry(game.id, [4, 0, 2, 3, 1])

        then:
        jdbcTemplate.queryForList("SELECT number FROM game_try WHERE game_id = ? ORDER BY number", Integer, UUID.fromString(game.id)) == [1, 2]
    }

    def "a solved game enters today's leaderboard under its stripped nickname"() {
        given:
        Map game = startGame()
        submitTry(game.id, SOLUTION)

        when:
        Map publishedGame = json(publishScore(game.id, " Heidi "))
        List leaderboard = new JsonSlurper().parseText(
                perform(get("/api/challenges/${TODAY}/leaderboard")).getContentAsString(StandardCharsets.UTF_8)) as List

        then:
        publishedGame.nickname == "Heidi"
        leaderboard.size() == 1
        leaderboard[0].nickname == "Heidi"
        leaderboard[0].tries == 1
        leaderboard[0].durationSeconds >= 0
        leaderboard[0].lutteSuisseChampion == false
    }

    def "a Lutte suisse champion keeps the badge on the leaderboard"() {
        given:
        Map game = startGame()
        submitTry(game.id, SOLUTION)

        when:
        perform(put("/api/games/${game.id}/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JsonOutput.toJson([nickname: "Heidi", lutteSuisseChampion: true])))
        List leaderboard = new JsonSlurper().parseText(
                perform(get("/api/challenges/${TODAY}/leaderboard")).getContentAsString(StandardCharsets.UTF_8)) as List

        then:
        leaderboard[0].lutteSuisseChampion == true
    }

    def "today's date comes from the server"() {
        expect:
        json(perform(get("/api/challenges/today"))).date == TODAY.toString()
    }

    def "an unsolved game can't enter the leaderboard"() {
        expect:
        publishScore(startGame().id, "Heidi").status == 409
    }

    def "a game enters the leaderboard only once"() {
        given:
        Map game = startGame()
        submitTry(game.id, SOLUTION)
        publishScore(game.id, "Heidi")

        expect:
        publishScore(game.id, "Peter").status == 409
    }

    def "a nickname enters the leaderboard once a day, whatever its case"() {
        given:
        Map firstGame = startGame()
        submitTry(firstGame.id, SOLUTION)
        publishScore(firstGame.id, "Heidi")
        Map secondGame = startGame()
        submitTry(secondGame.id, SOLUTION)

        expect:
        publishScore(secondGame.id, " heidi ").status == 409
        json(publishScore(secondGame.id, "Peter")).nickname == "Peter"
    }

    def "the same nickname is free again the next day"() {
        given:
        def yesterday = TODAY.minusDays(1)
        scheduleRound(yesterday)
        def yesterdayGameId = UUID.randomUUID()
        jdbcTemplate.update("INSERT INTO game (id, round_date, started_at, nickname) VALUES (?, ?, ?, ?)",
                yesterdayGameId, yesterday, Timestamp.from(Instant.now().minusSeconds(86400)), "Heidi")
        Map game = startGame()
        submitTry(game.id, SOLUTION)

        expect:
        json(publishScore(game.id, "Heidi")).nickname == "Heidi"
    }

    def "rejects the nickname '#nickname'"() {
        given:
        Map game = startGame()
        submitTry(game.id, SOLUTION)

        expect:
        publishScore(game.id, nickname).status == 400

        where:
        nickname << [null, "  ", "a" * 21]
    }

    private MockHttpServletResponse publishScore(Object gameId, String nickname) {
        perform(put("/api/games/${gameId}/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JsonOutput.toJson([nickname: nickname])))
    }

    private void doesNotGiveTheOrderAway(Map game) {
        def keys = []
        def values = []
        collect(game, keys, values)
        assert keys.intersect(HIDDEN_KEYS).isEmpty()
        def years = SHOWN_EVENTS.collect { deck.byId(it).year() }
        assert values.findAll { it instanceof Number }.intersect(years).isEmpty()
        assert values.findAll { it instanceof String }.intersect(SHOWN_EVENTS).isEmpty()
    }

    private static void collect(Object node, List keys, List values) {
        if (node instanceof Map) {
            node.each { key, value ->
                keys << key
                collect(value, keys, values)
            }
        } else if (node instanceof List) {
            node.each { collect(it, keys, values) }
        } else {
            values << node
        }
    }

    private Map startGame() {
        json(perform(post("/api/games")))
    }

    private MockHttpServletResponse submitTry(String gameId, List<Integer> order) {
        perform(post("/api/games/${gameId}/tries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JsonOutput.toJson([order: order])))
    }

    private MockHttpServletResponse submitTry(UUID gameId, List<Integer> order) {
        submitTry(gameId.toString(), order)
    }

    private MockHttpServletResponse perform(MockHttpServletRequestBuilder request) {
        mockMvc.perform(request).andReturn().response
    }

    private static Map json(MockHttpServletResponse response) {
        assert response.status in [200, 201]
        new JsonSlurper().parseText(response.getContentAsString(StandardCharsets.UTF_8)) as Map
    }

}
