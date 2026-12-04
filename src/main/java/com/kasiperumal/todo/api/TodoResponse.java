package com.kasiperumal.todo.api;

import com.kasiperumal.todo.domain.Todo;
import java.time.Instant;
import java.time.LocalDate;

public record TodoResponse(
        Long id,
        String title,
        String description,
        boolean completed,
        LocalDate dueDate,
        boolean overdue,
        Instant createdAt,
        Instant updatedAt) {

    static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getDueDate(),
                todo.isOverdue(),
                todo.getCreatedAt(),
                todo.getUpdatedAt());
    }
}
