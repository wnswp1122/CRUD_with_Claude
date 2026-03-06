package com.example.board.controller;

import com.example.board.entity.Board;
import com.example.board.exception.BoardNotFoundException;
import com.example.board.service.BoardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BoardController.class,
        excludeAutoConfiguration = SpringDataWebAutoConfiguration.class)
class BoardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BoardService boardService;

    @Test
    @DisplayName("GET /board - 목록 페이지 반환")
    void list() throws Exception {
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");
        Page<Board> page = new PageImpl<>(List.of(board));
        given(boardService.findAll(any(Pageable.class))).willReturn(page);

        mockMvc.perform(get("/board"))
                .andExpect(status().isOk())
                .andExpect(view().name("board/list"))
                .andExpect(model().attributeExists("boardPage"));
    }

    @Test
    @DisplayName("GET /board/write - 글쓰기 폼 반환")
    void writeForm() throws Exception {
        mockMvc.perform(get("/board/write"))
                .andExpect(status().isOk())
                .andExpect(view().name("board/write"))
                .andExpect(model().attributeExists("board"));
    }

    @Test
    @DisplayName("POST /board/write - 유효한 입력 시 저장 후 상세 페이지로 리다이렉트")
    void write_success() throws Exception {
        given(boardService.save(any(Board.class))).willReturn(1L);

        mockMvc.perform(post("/board/write")
                        .param("title", "제목")
                        .param("author", "작성자")
                        .param("content", "내용"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/board/1"));
    }

    @Test
    @DisplayName("POST /board/write - 빈 제목 입력 시 글쓰기 폼 재반환")
    void write_validationFail() throws Exception {
        mockMvc.perform(post("/board/write")
                        .param("title", "")
                        .param("author", "작성자")
                        .param("content", "내용"))
                .andExpect(status().isOk())
                .andExpect(view().name("board/write"));
    }

    @Test
    @DisplayName("GET /board/{id} - 상세 페이지 반환")
    void detail() throws Exception {
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");
        given(boardService.findById(1L)).willReturn(board);

        mockMvc.perform(get("/board/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("board/detail"))
                .andExpect(model().attributeExists("board"));
    }

    @Test
    @DisplayName("GET /board/{id} - 존재하지 않는 게시글 조회 시 404 반환")
    void detail_notFound() throws Exception {
        given(boardService.findById(999L)).willThrow(new BoardNotFoundException(999L));

        mockMvc.perform(get("/board/999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    @DisplayName("GET /board/{id}/edit - 수정 폼 반환")
    void editForm() throws Exception {
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");
        given(boardService.findById(1L)).willReturn(board);

        mockMvc.perform(get("/board/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("board/edit"))
                .andExpect(model().attributeExists("board"));
    }

    @Test
    @DisplayName("POST /board/{id}/edit - 유효한 입력 시 수정 후 상세 페이지로 리다이렉트")
    void edit_success() throws Exception {
        mockMvc.perform(post("/board/1/edit")
                        .param("title", "수정 제목")
                        .param("author", "작성자")
                        .param("content", "수정 내용"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/board/1"));

        verify(boardService).update(eq(1L), any(Board.class));
    }

    @Test
    @DisplayName("POST /board/{id}/edit - 빈 내용 입력 시 수정 폼 재반환")
    void edit_validationFail() throws Exception {
        mockMvc.perform(post("/board/1/edit")
                        .param("title", "제목")
                        .param("author", "작성자")
                        .param("content", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("board/edit"));
    }

    @Test
    @DisplayName("POST /board/{id}/delete - 삭제 후 목록으로 리다이렉트")
    void delete() throws Exception {
        mockMvc.perform(post("/board/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/board"));

        verify(boardService).delete(1L);
    }
}
