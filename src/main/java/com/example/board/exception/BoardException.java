package com.example.board.exception;

import org.springframework.http.HttpStatus;

public abstract class BoardException extends RuntimeException {

    private final HttpStatus status;

    protected BoardException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
