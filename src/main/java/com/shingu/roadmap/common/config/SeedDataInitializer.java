package com.shingu.roadmap.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;

/**
 * 서버 시작 시 비어 있는 기준 데이터 테이블에만 초기 데이터를 넣습니다.
 *
 * <p>spring.sql.init 은 시작할 때마다 INSERT 를 반복해 두 번째 실행부터 PK 중복으로 실패하므로 사용하지 않습니다.
 * 전체가 한 트랜잭션이라 중간에 실패하면 모두 롤백되고, 다음 실행에서 다시 시도합니다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // 외부 API 를 호출하는 JobScheduler 보다 먼저 실행
@RequiredArgsConstructor
@Slf4j
public class SeedDataInitializer implements ApplicationRunner {

    record Seed(String table, String script) {
    }

    // FK 때문에 부모 테이블이 먼저 와야 합니다.
    static final List<Seed> SEEDS = List.of(
            new Seed("industry_group", "database/001_industry_group_202509090201.sql"),
            new Seed("industry", "database/002_industry_202509090201.sql"),
            new Seed("industry_keyword", "database/003_industry_keyword_202509090201.sql"),
            new Seed("saramin_job_group", "database/004_saramin_job_group_202509090200.sql"),
            new Seed("saramin_job", "database/005_saramin_job_202509090200.sql"),
            new Seed("saramin_job_keyword", "database/006_saramin_job_keyword_202509090200.sql"),
            new Seed("saramin_region", "database/007_saramin_region_202509090200.sql"),
            new Seed("work24employment_center", "database/008_work24employment_center_202509090159.sql"),
            new Seed("certificate", "database/009_certificate_202509090231.sql")
    );

    // DDL 은 MariaDB 에서 암묵적 커밋을 일으키므로 반드시 모든 INSERT 이후에 실행합니다.
    static final List<String> SCHEMA_SCRIPTS = List.of(
            "database/010_diagnosis_results_index_optimization_202511240000.sql",
            "database/011_introduction_text_columns_202612290000.sql"
    );

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (Seed seed : SEEDS) {
            if (hasRows(seed.table())) {
                log.debug("초기 데이터 건너뜀 (이미 존재): {}", seed.table());
                continue;
            }
            execute(seed.script());
            log.info("초기 데이터 적재 완료: {}", seed.table());
        }
        SCHEMA_SCRIPTS.forEach(this::execute);
    }

    private boolean hasRows(String table) {
        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject("SELECT EXISTS (SELECT 1 FROM " + table + ")", Boolean.class));
    }

    private void execute(String script) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(script));
        populator.setSqlScriptEncoding("UTF-8");
        populator.execute(dataSource);
    }
}
