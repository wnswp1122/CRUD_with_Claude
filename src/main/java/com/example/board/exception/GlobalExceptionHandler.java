package com.example.board.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 전역 예외 핸들러
 * - BoardException 기반 클래스 하나만 처리 → 새 예외 추가 시 이 클래스 수정 불필요 (OCP)
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BoardException.class)
    public String handleBoardException(BoardException e, Model model,
                                       jakarta.servlet.http.HttpServletResponse response) {
        response.setStatus(e.getStatus().value());
        model.addAttribute("message", e.getMessage());
        return resolveViewName(e.getStatus());
    }

    private String resolveViewName(HttpStatus status) {
        return "error/" + status.value();
    }
}
