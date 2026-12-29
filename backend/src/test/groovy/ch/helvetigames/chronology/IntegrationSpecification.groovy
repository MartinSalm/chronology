package ch.helvetigames.chronology

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.annotation.Transactional
import spock.lang.Specification

@Import(TestcontainersConfiguration)
@SpringBootTest(properties = "deck.location=classpath:test-deck.yaml")
@AutoConfigureMockMvc
@Transactional
abstract class IntegrationSpecification extends Specification {

    @Autowired
    JdbcTemplate jdbcTemplate

}
