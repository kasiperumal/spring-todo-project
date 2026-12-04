package com.kasiperumal.todo.domain;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(long id) {
        super("Todo " + id + " was not found");
    }
}
