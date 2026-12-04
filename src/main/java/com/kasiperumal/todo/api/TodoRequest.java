package com.kasiperumal.todo.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Body of a create or update. An omitted {@code completed} means false. An omitted {@code dueDate} clears it on PUT. */
public record TodoRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Boolean completed,
        @ValidDueDate String dueDate) {

    private static final DateTimeFormatter STRICT = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }

    LocalDate parsedDueDate() {
        if (dueDate == null) return null;
        try {
            return LocalDate.parse(dueDate, STRICT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
