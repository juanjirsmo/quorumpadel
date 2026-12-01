package com.juanjoselesta.quorumpadel.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Anadimose esto para que se active cuando cuando un controlador o servicio
    // lanza
    // un ResourceNotFoundException ue no sea capturado localmente por un try-catch
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "error/404";
    }

    // Anadimos esto para detectar si ocurre un error de integridad en la base de
    // datos
    // Extraemos el mensaje de causa raiz mas especifico
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrityViolation(DataIntegrityViolationException ex, Model model) {
        model.addAttribute("mensaje", ex.getMostSpecificCause().getMessage());
        return "error/error-db";
    }
}
