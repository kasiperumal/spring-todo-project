package com.kasiperumal.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:logging-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class RequestLoggingTest {

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void resetCapture() {
        LogCapture.clear();
    }

    @Test
    void getRequestEmitsLogLineWithMethodPathStatusAndDuration() throws Exception {
        mvc.perform(get("/api/todos")).andExpect(status().isOk());

        String line = LogCapture.getLastLine();
        assertThat(line).isNotNull();
        assertThat(line).contains("GET");
        assertThat(line).contains("/api/todos");
        assertThat(line).contains("200");
        assertThat(line).matches(".*\\d+ms.*");
    }
}
