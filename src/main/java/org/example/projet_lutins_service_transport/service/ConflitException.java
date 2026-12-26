package org.example.projet_lutins_service_transport.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Action impossible dans l'etat actuel (zone bloquee, traineau deja parti...) : renvoyee en HTTP 409. */
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflitException extends RuntimeException {
    public ConflitException(String message) {
        super(message);
    }
}
