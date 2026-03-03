package com.qa.todo.mapper;

import com.qa.todo.model.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TodoMapper {

    void insert(Todo todo);

    Optional<Todo> findById(@Param("id") Long id);

    Optional<Todo> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    List<Todo> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    List<Todo> findByUserIdAndCompletedOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("completed") Boolean completed);

    List<Todo> findByUserIdAndPriorityOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("priority") String priority);

    List<Todo> findByUserIdAndTitleContainingOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("keyword") String keyword);

    void update(Todo todo);

    void deleteById(@Param("id") Long id);

    boolean existsByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
