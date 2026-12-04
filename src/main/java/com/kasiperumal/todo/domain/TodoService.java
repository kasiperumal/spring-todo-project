package com.kasiperumal.todo.domain;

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

    public Todo create(String title, String description, boolean completed) {
        return repository.save(new Todo(title, description, completed));
    }

    @Transactional(readOnly = true)
    public List<Todo> list(Boolean completed) {
        return completed == null
                ? repository.findAllByOrderById()
                : repository.findByCompletedOrderById(completed);
    }

    @Transactional(readOnly = true)
    public Todo get(long id) {
        return repository.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
    }

    public Todo update(long id, String title, String description, boolean completed) {
        Todo todo = get(id);
        todo.update(title, description, completed);
        return todo;
    }

    public void delete(long id) {
        repository.delete(get(id));
    }
}
