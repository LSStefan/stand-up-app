package com.example.stand_up_app.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/** Erorile din controllerele API au acelasi format JSON (ProblemDetail), fara detalii interne. */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> erori = new TreeMap<>();
        for (FieldError eroare : ex.getBindingResult().getFieldErrors()) {
            erori.putIfAbsent(eroare.getField(), eroare.getDefaultMessage());
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Datele trimise nu sunt valide.");
        problema.setProperty("erori", erori);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }
}
