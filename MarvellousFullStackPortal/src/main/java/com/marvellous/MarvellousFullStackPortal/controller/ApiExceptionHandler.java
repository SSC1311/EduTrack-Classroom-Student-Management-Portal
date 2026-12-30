package com.marvellous.MarvellousFullStackPortal.controller;
import com.marvellous.MarvellousFullStackPortal.service.ConflictException;
import com.marvellous.MarvellousFullStackPortal.service.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<Map<String,Object>> notFound(ResourceNotFoundException ex){return response(HttpStatus.NOT_FOUND,ex.getMessage());}
 @ExceptionHandler(ConflictException.class) public ResponseEntity<Map<String,Object>> conflict(ConflictException ex){return response(HttpStatus.CONFLICT,ex.getMessage());}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> badRequest(IllegalArgumentException ex){return response(HttpStatus.BAD_REQUEST,ex.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){String message=ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Invalid request");return response(HttpStatus.BAD_REQUEST,message);}
 @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<Map<String,Object>> unreadable(HttpMessageNotReadableException ex){return response(HttpStatus.BAD_REQUEST,"Request body is missing or contains invalid data (check date format: YYYY-MM-DD).");}
 private ResponseEntity<Map<String,Object>> response(HttpStatus status,String message){Map<String,Object> body=new LinkedHashMap<>();body.put("timestamp",Instant.now());body.put("status",status.value());body.put("error",status.getReasonPhrase());body.put("message",message);return ResponseEntity.status(status).body(body);}
}
