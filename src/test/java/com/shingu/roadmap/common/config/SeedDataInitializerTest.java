package com.shingu.roadmap.common.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SeedDataInitializerTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final DataSource dataSource = mock(DataSource.class);
    private final Statement statement = mock(Statement.class);
    private final SeedDataInitializer initializer = new SeedDataInitializer(jdbcTemplate, dataSource);

    @BeforeEach
    void setUp() throws Exception {
        Connection connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
    }

    @Test
    @DisplayName("모든 테이블에 데이터가 있으면 INSERT 를 실행하지 않는다")
    void skipsWhenTablesHaveRows() throws Exception {
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class))).thenReturn(true);

        initializer.run(null);

        verify(statement, never()).execute(startsWith("INSERT"));
    }

    @Test
    @DisplayName("비어 있는 테이블에만 INSERT 를 실행한다")
    void seedsOnlyEmptyTable() throws Exception {
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class))).thenReturn(true);
        when(jdbcTemplate.queryForObject(contains("FROM certificate)"), eq(Boolean.class))).thenReturn(false);

        initializer.run(null);

        verify(statement, atLeastOnce()).execute(startsWith("INSERT INTO certificate "));
        verify(statement, never()).execute(argThat(sql ->
                sql.startsWith("INSERT") && !sql.startsWith("INSERT INTO certificate ")));
    }

    @Test
    @DisplayName("각 SQL 파일은 지정된 테이블에만 INSERT 한다")
    void scriptsMatchTables() throws Exception {
        for (SeedDataInitializer.Seed seed : SeedDataInitializer.SEEDS) {
            String sql = new ClassPathResource(seed.script()).getContentAsString(StandardCharsets.UTF_8);
            Matcher matcher = Pattern.compile("INSERT INTO (\\w+)").matcher(sql);
            assertThat(matcher.results().map(r -> r.group(1)).distinct()).containsExactly(seed.table());
        }
    }
}
