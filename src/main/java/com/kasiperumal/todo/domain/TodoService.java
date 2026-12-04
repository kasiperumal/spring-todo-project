package com.kasiperumal.todo.domain;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TodoService {

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public Todo create(String title, String description, boolean completed, LocalDate dueDate) {
        return repository.save(new Todo(title, description, completed, dueDate));
    }

    @Transactional(readOnly = true)
    public List<Todo> list(Boolean completed, Boolean overdue) {
        if (overdue == null) {
            return completed == null
                    ? repository.findAllByOrderById()
                    : repository.findByCompletedOrderById(completed);
        }
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        if (overdue) {
            if (Boolean.TRUE.equals(completed)) return List.of();
            return repository.findOverdueOrderById(today);
        } else {
            if (Boolean.TRUE.equals(completed)) return repository.findByCompletedOrderById(true);
            if (Boolean.FALSE.equals(completed)) return repository.findNotCompletedAndNotOverdueOrderById(today);
            return repository.findNotOverdueOrderById(today);
        }
    }

    @Transactional(readOnly = true)
    public Todo get(long id) {
        return repository.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
    }

    public Todo update(long id, String title, String description, boolean completed, LocalDate dueDate) {
        Todo todo = get(id);
        todo.update(title, description, completed, dueDate);
        return todo;
    }

    public void delete(long id) {
        repository.delete(get(id));
    }
}
