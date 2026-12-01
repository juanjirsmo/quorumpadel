package com.juanjoselesta.quorumpadel.exception;

public class ResourceNotFoundException extends RuntimeException {

    // Permitimos que una capa de servicio o repositorio lance un
    // trows ResourceNotFoundException cuando no encuentra un recurso solicitado.
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
