package com.laura.habit_tracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice //Глобальный обработчик ошибок для обычных Controller и MVC.
public class GlobalExceptionHandler {

  @ExceptionHandler(HabitNotFoundException.class) //Метод, который обрабатывает конкретный тип ошибки.
  public ResponseEntity<String> habitNotFound(HabitNotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage()); //404
  }
  @ExceptionHandler(RecordAlreadyExistsException.class)
  public ResponseEntity<String> recordAlreadyExists(RecordAlreadyExistsException e){
    return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage()); //409
  }
  @ExceptionHandler(AuthenticationFailedException.class)
  public ResponseEntity<String> authenticationFailed(AuthenticationFailedException e) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage()); //401
  }
  @ExceptionHandler(UserAlreadyExistsException.class)
  public ResponseEntity<String> userAlreadyExists(UserAlreadyExistsException e) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage()); //409
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> validationException (MethodArgumentNotValidException e) {
    Map<String, String> errors = new HashMap<>();
    e.getBindingResult().getFieldErrors()
        .forEach(error-> errors.put(error.getField(), error.getDefaultMessage()));
    return ResponseEntity.badRequest().body(errors);
  }
  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<String> userNotFoundException (UserNotFoundException e) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
  }
}

