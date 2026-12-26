package org.example.projet_lutins_service_transport.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Zone ou tournee inconnue : renvoyee en HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IntrouvableException extends RuntimeException {
    public IntrouvableException(String message) {
        super(message);
    }
}
