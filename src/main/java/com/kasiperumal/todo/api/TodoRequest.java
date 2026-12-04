package com.kasiperumal.todo.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of a create or update. An omitted {@code completed} means false. */
public record TodoRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Boolean completed) {

    boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }
}
