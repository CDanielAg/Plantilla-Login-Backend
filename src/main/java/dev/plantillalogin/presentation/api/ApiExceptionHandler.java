package dev.plantillalogin.presentation.api;

import dev.plantillalogin.application.AuthException;
import dev.plantillalogin.infrastructure.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.*;

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(AuthException.class) ResponseEntity<?> auth(AuthException e,HttpServletRequest r){return problem(e.status(),e.code(),e.getMessage(),r,List.of());}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validation(MethodArgumentNotValidException e,HttpServletRequest r){var fields=e.getBindingResult().getFieldErrors().stream().map(f->new FieldError(f.getField(),"INVALID_"+f.getField().toUpperCase(Locale.ROOT),f.getDefaultMessage())).toList();return problem(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Revisa los campos indicados.",r,fields);}
    private ResponseEntity<?> problem(HttpStatus status,String code,String detail,HttpServletRequest r,List<FieldError> fields){var body=new LinkedHashMap<String,Object>();body.put("type",URI.create("https://docs.example.com/problems/"+code.toLowerCase(Locale.ROOT).replace('_','-')));body.put("title",status.getReasonPhrase());body.put("status",status.value());body.put("code",code);body.put("detail",detail);body.put("instance",r.getRequestURI());body.put("correlationId",r.getHeader(CorrelationIdFilter.HEADER));if(!fields.isEmpty())body.put("fieldErrors",fields);return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);}
    record FieldError(String field,String code,String message){}
}

