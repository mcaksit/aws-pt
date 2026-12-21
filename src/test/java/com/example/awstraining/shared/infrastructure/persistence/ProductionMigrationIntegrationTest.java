package com.example.awstraining.shared.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the production migration against an isolated PostgreSQL-compatible H2 database.
 * Hibernate validation during application startup also proves that the migrated columns
 * remain compatible with the current JPA entities.
 *
 * @author Mehmet Aksit
 * @since 2026-12-21
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:production-migration;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class ProductionMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateTheVersionedCoreSchema() {
        Integer appliedMigrationCount = jdbcTemplate.queryForObject(
                "select count(*) from \"flyway_schema_history\" "
                        + "where \"version\" = '1' and \"success\" = true",
                Integer.class);
        Integer coreTableCount = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.tables "
                        + "where table_schema = 'PUBLIC' "
                        + "and table_name in ('PLATFORM_USERS', 'SERVICE_REQUESTS', 'ASSIGNMENTS')",
                Integer.class);

        assertThat(appliedMigrationCount).isEqualTo(1);
        assertThat(coreTableCount).isEqualTo(3);
    }
}
