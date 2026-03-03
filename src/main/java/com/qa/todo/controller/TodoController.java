package com.qa.todo.controller;

import com.qa.todo.dto.TodoRequest;
import com.qa.todo.dto.TodoResponse;
import com.qa.todo.model.Todo;
import com.qa.todo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/todos", produces = "application/json")
@RequiredArgsConstructor
@Tag(name = "Todo", description = "할 일 관리 API")
public class TodoController {

    private final TodoService todoService;

    private Long getUserId(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("로그인이 필요합니다");
        }
        return userId;
    }

    @GetMapping
    @Operation(summary = "전체 할 일 조회", description = "로그인한 사용자의 모든 할 일을 조회합니다")
    public ResponseEntity<List<TodoResponse>> getAllTodos(HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.getAllTodosByUserId(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "할 일 단건 조회", description = "특정 할 일을 조회합니다")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id, HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.getTodoById(id, userId));
    }

    @PostMapping
    @Operation(summary = "할 일 생성", description = "새로운 할 일을 생성합니다")
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody TodoRequest request,
            HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(todoService.createTodo(request, userId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "할 일 수정", description = "할 일을 수정합니다")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request,
            HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.updateTodo(id, request, userId));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "완료 상태 토글", description = "할 일의 완료 상태를 토글합니다")
    public ResponseEntity<TodoResponse> toggleComplete(@PathVariable Long id, HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.toggleComplete(id, userId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "할 일 삭제", description = "할 일을 삭제합니다")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, HttpSession session) {
        Long userId = getUserId(session);
        todoService.deleteTodo(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filter/completed")
    @Operation(summary = "완료 상태로 필터링", description = "완료/미완료 상태로 할 일을 필터링합니다")
    public ResponseEntity<List<TodoResponse>> getByCompleted(
            @RequestParam Boolean completed,
            HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.getByCompleted(completed, userId));
    }

    @GetMapping("/filter/priority")
    @Operation(summary = "우선순위로 필터링", description = "우선순위로 할 일을 필터링합니다")
    public ResponseEntity<List<TodoResponse>> getByPriority(
            @RequestParam Todo.Priority priority,
            HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.getByPriority(priority, userId));
    }

    @GetMapping("/search")
    @Operation(summary = "제목 검색", description = "제목으로 할 일을 검색합니다")
    public ResponseEntity<List<TodoResponse>> searchByTitle(
            @RequestParam String keyword,
            HttpSession session) {
        Long userId = getUserId(session);
        return ResponseEntity.ok(todoService.searchByTitle(keyword, userId));
    }
}
