package com.project.fitness.Exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class GlobalException {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> MethodArgumentExceptionHandler(MethodArgumentNotValidException ex){
        Map<String,String> errors=new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error->
                        errors.put(error.getField(),error.getDefaultMessage())
                );
        return ResponseEntity.badRequest().body(errors);
    }
    @ExceptionHandler({RuntimeException.class,IllegalArgumentException.class})
    public ResponseEntity<Map<String,String>> RuntimeException(Exception e){
        Map<String,String> rn=new HashMap<>();
        rn.put("Error",e.getMessage());
        return ResponseEntity.badRequest().body(rn);
    }
}
