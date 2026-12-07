package com.kasiperumal.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.kasiperumal.todo.api.RequestLoggingFilter;
import com.kasiperumal.todo.domain.TodoRepository;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:logging-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class RequestLoggingFilterTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TodoRepository repository;

    private Logger filterLogger;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        filterLogger = (Logger) LoggerFactory.getLogger(RequestLoggingFilter.class);
        appender = new ListAppender<>();
        appender.start();
        filterLogger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        filterLogger.detachAppender(appender);
    }

    @Test
    void logsOneLinePerGetRequest() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());

        assertThat(appender.list).hasSize(1);
        String message = appender.list.get(0).getFormattedMessage();
        assertThat(appender.list.get(0).getLevel()).isEqualTo(Level.INFO);
        assertThat(message).contains("GET");
        assertThat(message).contains("/actuator/health");
        assertThat(message).contains("200");
        assertThat(message).containsPattern("\\d+ms");
    }

    @Test
    void logsOneLinePerPostRequest() throws Exception {
        mvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"log test\"}"))
                .andExpect(status().isCreated());

        assertThat(appender.list).hasSize(1);
        String message = appender.list.get(0).getFormattedMessage();
        assertThat(message).contains("POST");
        assertThat(message).contains("/api/todos");
        assertThat(message).contains("201");
    }

    @Test
    void logsStatusCodeForErrorResponse() throws Exception {
        mvc.perform(get("/api/todos/999999")).andExpect(status().isNotFound());

        assertThat(appender.list).hasSize(1);
        String message = appender.list.get(0).getFormattedMessage();
        assertThat(message).contains("GET");
        assertThat(message).contains("/api/todos/999999");
        assertThat(message).contains("404");
    }

    @Test
    void logsOneLinePerRequestForMultipleRequests() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/api/todos")).andExpect(status().isOk());

        assertThat(appender.list).hasSize(2);
        List<String> messages = appender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();
        assertThat(messages).anyMatch(m -> m.contains("/actuator/health") && m.contains("200"));
        assertThat(messages).anyMatch(m -> m.contains("/api/todos") && m.contains("200"));
    }

    @Test
    void logLineDoesNotContainRequestOrResponseBody() throws Exception {
        mvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"secret content\"}"))
                .andExpect(status().isCreated());

        assertThat(appender.list).hasSize(1);
        String message = appender.list.get(0).getFormattedMessage();
        assertThat(message).doesNotContain("secret content");
    }

    @Test
    void logsDeleteRequest() throws Exception {
        mvc.perform(delete("/api/todos/999999")).andExpect(status().isNotFound());

        assertThat(appender.list).hasSize(1);
        String message = appender.list.get(0).getFormattedMessage();
        assertThat(message).contains("DELETE");
        assertThat(message).contains("/api/todos/999999");
        assertThat(message).contains("404");
    }
}
