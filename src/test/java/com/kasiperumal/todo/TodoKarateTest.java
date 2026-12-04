package com.kasiperumal.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Runs the feature files in {@code src/test/resources/karate}. With {@code -DbaseUrl=...} they
 * test that running application; without it, one is started on a free port.
 */
class TodoKarateTest {

    @Test
    void todoApi() {
        String baseUrl = System.getProperty("baseUrl", "");
        if (!baseUrl.isBlank()) {
            runFeatures(baseUrl);
            return;
        }
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(TodoApplication.class)
                .run("--server.port=0",
                        "--server.address=127.0.0.1",
                        "--spring.datasource.url=jdbc:h2:mem:karate-test;DB_CLOSE_DELAY=-1")) {
            runFeatures("http://127.0.0.1:" + context.getEnvironment().getProperty("local.server.port"));
        }
    }

    private static void runFeatures(String baseUrl) {
        // Also writes build/karate-reports/karate-summary-json.txt.
        Results results = Runner.path("classpath:karate")
                .systemProperty("baseUrl", baseUrl)
                .reportDir("build/karate-reports")
                .parallel(1);
        assertTrue(results.getScenariosTotal() > 0, "no Karate scenarios ran");
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }
}
