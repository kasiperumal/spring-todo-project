package com.kasiperumal.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kasiperumal.todo.domain.Todo;
import com.kasiperumal.todo.domain.TodoRepository;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:controller-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class TodoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TodoRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void createsATodo() throws Exception {
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Buy milk", "description": "Two litres"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Buy milk"))
                .andExpect(jsonPath("$.completed").value(false));

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void rejectsABlankTitle() throws Exception {
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());

        assertThat(repository.count()).isZero();
    }

    @Test
    void rejectsOverlongFields() throws Exception {
        String body = "{\"title\": \"%s\", \"description\": \"%s\"}"
                .formatted("t".repeat(201), "d".repeat(2001));

        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void listsAndFiltersByCompletion() throws Exception {
        repository.save(new Todo("open", null, false, null));
        repository.save(new Todo("done", null, true, null));

        mvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(get("/api/todos").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("done"));
    }

    @Test
    void updatesATodo() throws Exception {
        Todo todo = repository.save(new Todo("draft", "notes", false, null));

        mvc.perform(put("/api/todos/{id}", todo.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "final", "completed": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("final"))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.completed").value(true));

        assertThat(repository.findById(todo.getId()).orElseThrow().getTitle()).isEqualTo("final");
    }

    @Test
    void deletesATodo() throws Exception {
        Todo todo = repository.save(new Todo("temporary", null, false, null));

        mvc.perform(delete("/api/todos/{id}", todo.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.existsById(todo.getId())).isFalse();
    }

    @Test
    void answersNotFoundForAMissingTodo() throws Exception {
        mvc.perform(get("/api/todos/{id}", 999_999)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/todos/{id}", 999_999)).andExpect(status().isNotFound());
        mvc.perform(put("/api/todos/{id}", 999_999).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "nothing"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void reportsHealth() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // DD-1, DD-2: dueDate is optional; every response includes dueDate (null when unset)
    @Test
    void dd1_dd2_dueDateOptionalAndReturnedInEveryResponse() throws Exception {
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "No due date"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueDate").doesNotExist())
                .andExpect(jsonPath("$.overdue").value(false));

        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "With due date", "dueDate": "2999-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueDate").value("2999-12-31"))
                .andExpect(jsonPath("$.overdue").value(false));
    }

    // DD-2: PUT accepts dueDate; response always includes dueDate
    @Test
    void dd2_putAcceptsDueDateAndResponseIncludesIt() throws Exception {
        Todo todo = repository.save(new Todo("task", null, false, null));

        mvc.perform(put("/api/todos/{id}", todo.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "task", "dueDate": "2999-12-31"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate").value("2999-12-31"));
    }

    // DD-3: PUT without dueDate clears it
    @Test
    void dd3_putWithoutDueDateClearsIt() throws Exception {
        LocalDate future = LocalDate.now(ZoneOffset.UTC).plusYears(1);
        Todo todo = repository.save(new Todo("task", null, false, future));

        mvc.perform(put("/api/todos/{id}", todo.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "task"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate").doesNotExist());
    }

    // DD-4: a past date is accepted
    @Test
    void dd4_pastDateIsAllowed() throws Exception {
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Past task", "dueDate": "2000-01-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueDate").value("2000-01-01"));
    }

    // DD-5: invalid dueDate values are rejected with 400 and errors.dueDate
    @Test
    void dd5_invalidDueDateRejectedWithErrors() throws Exception {
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bad", "dueDate": "next week"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dueDate").isString());

        assertThat(repository.count()).isZero();

        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bad", "dueDate": "2027-02-30"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dueDate").isString());

        assertThat(repository.count()).isZero();
    }

    // DD-6: overdue is true only when not completed and dueDate is before today; completed todo is not overdue
    @Test
    void dd6_overdueComputedFromCompletionAndDueDate() throws Exception {
        String createResult = mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Overdue task", "dueDate": "2000-01-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.overdue").value(true))
                .andReturn().getResponse().getContentAsString();

        // Extract id from JSON response
        String id = createResult.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/todos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Overdue task", "dueDate": "2000-01-01", "completed": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdue").value(false));

        // Future date: not overdue
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Future task", "dueDate": "2999-12-31"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.overdue").value(false));

        // No due date: not overdue
        mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "No due date task"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.overdue").value(false));
    }

    // DD-7: overdue filter on GET /api/todos
    @Test
    void dd7_overdueFilterOnList() throws Exception {
        repository.save(new Todo("past open", null, false, LocalDate.of(2000, 1, 1)));
        repository.save(new Todo("future open", null, false, LocalDate.of(2999, 12, 31)));
        repository.save(new Todo("no date", null, false, null));

        mvc.perform(get("/api/todos").param("overdue", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("past open"));

        mvc.perform(get("/api/todos").param("overdue", "false").param("completed", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title").value(org.hamcrest.Matchers.hasItems("future open", "no date")))
                .andExpect(jsonPath("$[*].title").value(org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("past open"))));
    }
}
