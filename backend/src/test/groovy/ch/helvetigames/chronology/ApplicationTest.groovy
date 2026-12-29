package ch.helvetigames.chronology

class ApplicationTest extends IntegrationSpecification {

    def "the application starts"() {
        expect:
        jdbcTemplate.queryForObject("SELECT 1", Integer) == 1
    }

}
