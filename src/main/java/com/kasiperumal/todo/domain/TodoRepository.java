package com.kasiperumal.todo.domain;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findAllByOrderById();

    List<Todo> findByCompletedOrderById(boolean completed);

    @Query("SELECT t FROM Todo t WHERE t.completed = false AND t.dueDate IS NOT NULL AND t.dueDate < :today ORDER BY t.id")
    List<Todo> findOverdueOrderById(@Param("today") LocalDate today);

    @Query("SELECT t FROM Todo t WHERE (t.completed = true OR t.dueDate IS NULL OR t.dueDate >= :today) ORDER BY t.id")
    List<Todo> findNotOverdueOrderById(@Param("today") LocalDate today);

    @Query("SELECT t FROM Todo t WHERE t.completed = false AND (t.dueDate IS NULL OR t.dueDate >= :today) ORDER BY t.id")
    List<Todo> findNotCompletedAndNotOverdueOrderById(@Param("today") LocalDate today);
}
