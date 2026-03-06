package com.example.board.exception;

import org.springframework.http.HttpStatus;

public class BoardNotFoundException extends BoardException {

    public BoardNotFoundException(Long id) {
        super("게시글을 찾을 수 없습니다. id=" + id, HttpStatus.NOT_FOUND);
    }
}
