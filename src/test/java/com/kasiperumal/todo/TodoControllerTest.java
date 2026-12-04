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
        repository.save(new Todo("open", null, false));
        repository.save(new Todo("done", null, true));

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
        Todo todo = repository.save(new Todo("draft", "notes", false));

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
        Todo todo = repository.save(new Todo("temporary", null, false));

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
}
