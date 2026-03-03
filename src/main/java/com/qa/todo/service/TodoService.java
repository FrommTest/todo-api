package com.qa.todo.service;

import com.qa.todo.dto.TodoRequest;
import com.qa.todo.dto.TodoResponse;
import com.qa.todo.mapper.TodoMapper;
import com.qa.todo.model.Todo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoMapper todoMapper;

    public List<TodoResponse> getAllTodosByUserId(Long userId) {
        return todoMapper.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    public TodoResponse getTodoById(Long id, Long userId) {
        Todo todo = todoMapper.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));
        return TodoResponse.from(todo);
    }

    public TodoResponse createTodo(TodoRequest request, Long userId) {
        Todo todo = Todo.builder()
                .userId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.getCompleted() != null ? request.getCompleted() : false)
                .priority(request.getPriority() != null ? request.getPriority() : Todo.Priority.MEDIUM)
                .dueDate(request.getDueDate())
                .build();

        todoMapper.insert(todo);
        return TodoResponse.from(todo);
    }

    public TodoResponse updateTodo(Long id, TodoRequest request, Long userId) {
        Todo todo = todoMapper.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            todo.setDueDate(request.getDueDate());
        }

        todoMapper.update(todo);
        return TodoResponse.from(todo);
    }

    public TodoResponse toggleComplete(Long id, Long userId) {
        Todo todo = todoMapper.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        todo.setCompleted(!todo.getCompleted());
        todoMapper.update(todo);
        return TodoResponse.from(todo);
    }

    public void deleteTodo(Long id, Long userId) {
        if (!todoMapper.existsByIdAndUserId(id, userId)) {
            throw new RuntimeException("Todo not found with id: " + id);
        }
        todoMapper.deleteById(id);
    }

    public List<TodoResponse> getByCompleted(Boolean completed, Long userId) {
        return todoMapper.findByUserIdAndCompletedOrderByCreatedAtDesc(userId, completed)
                .stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    public List<TodoResponse> getByPriority(Todo.Priority priority, Long userId) {
        return todoMapper.findByUserIdAndPriorityOrderByCreatedAtDesc(userId, priority.name())
                .stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    public List<TodoResponse> searchByTitle(String keyword, Long userId) {
        return todoMapper.findByUserIdAndTitleContainingOrderByCreatedAtDesc(userId, keyword)
                .stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }
}
