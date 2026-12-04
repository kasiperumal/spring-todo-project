package com.kasiperumal.todo.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findAllByOrderById();

    List<Todo> findByCompletedOrderById(boolean completed);
}
