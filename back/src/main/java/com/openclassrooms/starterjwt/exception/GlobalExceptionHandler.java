package com.openclassrooms.starterjwt.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleSecurityException(Exception exception) {
        ProblemDetail errorDetail = null;

        // TODO send this stack trace to an observability tool
        // exception.printStackTrace();

        // validation errors
        if (exception instanceof NumberFormatException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
            errorDetail.setProperty("description", "Le format du nombre est incorrect");
        }
        if (exception instanceof MethodArgumentNotValidException)
        {
            MethodArgumentNotValidException argumentNotValidException = (MethodArgumentNotValidException) exception;

            log.error(exception.getClass().getCanonicalName());
            String message = "";
            log.error(argumentNotValidException.getDetailMessageArguments().toString());
            log.error(String.valueOf(argumentNotValidException.getDetailMessageArguments().length));
            for (ObjectError error: argumentNotValidException.getBindingResult().getAllErrors())
            {
                FieldError fieldError = (FieldError) error;
                message = message + fieldError.getField() + " - " + error.getDefaultMessage() + "\r\n";
            }
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, message);
            errorDetail.setProperty("description", "Une erreur de validation s'est produite");    
        }

        // auth errors
        if (exception instanceof AuthorizationDeniedException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
            errorDetail.setProperty("description", "Vous n'êtes pas autorisé à effectuer cette action");
        }
        if (exception instanceof BadCredentialsException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
            errorDetail.setProperty("description", "Le nom d'utilisateur ou le mot de passe est incorrect");
        }
        // auth errors
        if (exception instanceof NotFoundException) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
            errorDetail.setProperty("description", "La ressource demandée est introuvable");
        }
        // unknown error
        if (errorDetail == null) {
            errorDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");
            log.error(exception.getClass().getCanonicalName());
            log.error(exception.getMessage());
            errorDetail.setProperty("description", "Erreur interne du serveur.");
        }

        if (errorDetail.getProperties().containsKey("description")) {
            log.error(errorDetail.getProperties().get("description").toString());
        }

        return errorDetail;
    }
}