package mage.example.mage.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException e) {
        log.error("RuntimeException: {}", e.getMessage(), e);
        
        String message = e.getMessage();
        if (message != null && message.contains("PREREQUISITE_MISSING")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("{\"error\": \"PREREQUISITE_MISSING\", \"message\": \"" + message + "\"}");
        }
        
        if (message != null && message.contains("already exist")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("{\"error\": \"" + message + "\"}");
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("{\"message\": \"" + (message != null ? message : "An error occurred") + "\"}");
    }
    
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> handleDataAccessException(DataAccessException e) {
        log.error("DataAccessException: {}", e.getMessage(), e);
        
        String message = e.getMessage();
        if (message != null) {
            // PostgreSQL duplicate key error
            if (message.contains("duplicate key") || message.contains("unique constraint") || 
                message.contains("uk_elv_lookup_code")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("{\"error\": \"DUPLICATE_LOOKUP_CODE\", \"message\": \"lookup_code already exists\"}");
            }
            
            // PostgreSQL relation/table doesn't exist
            if (message.contains("relation") && message.contains("does not exist")) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\": \"Database table not found. Please ensure tables are created in the 'mage' schema.\"}");
            }
            
            // PostgreSQL schema doesn't exist
            if (message.contains("schema") && message.contains("does not exist")) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\": \"Database schema 'mage' not found. Please create the schema first.\"}");
            }
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("{\"message\": \"Database error: " + (message != null ? message : "Unknown error") + "\"}");
    }
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error("HttpMessageNotReadableException: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("{\"message\": \"Invalid request body. Please check the JSON format and required fields.\"}");
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        log.error("Exception: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("{\"message\": \"Internal server error: " + (e.getMessage() != null ? e.getMessage() : "Unknown error") + "\"}");
    }
}

