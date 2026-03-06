package com.example.board;

import com.example.board.entity.Board;
import com.example.board.exception.BoardNotFoundException;
import com.example.board.repository.BoardRepository;
import com.example.board.service.BoardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * BoardService 단위 테스트
 * - @ExtendWith(MockitoExtension.class): Spring 컨텍스트 없이 Mockito만 사용 (빠름)
 * - @Mock: 가짜 객체 생성
 * - @InjectMocks: @Mock 객체를 주입해 실제 객체 생성
 */
@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @InjectMocks
    private BoardServiceImpl boardService;

    @Test
    @DisplayName("게시글 저장 성공")
    void save() {
        // given
        Board board = new Board();
        board.setTitle("테스트 제목");
        board.setAuthor("작성자");
        board.setContent("내용");

        Board saved = new Board();
        saved.setTitle("테스트 제목");
        saved.setAuthor("작성자");
        saved.setContent("내용");

        given(boardRepository.save(any(Board.class))).willReturn(saved);

        // when
        boardService.save(board);

        // then
        verify(boardRepository).save(board);
    }

    @Test
    @DisplayName("게시글 목록 조회 성공")
    void findAll() {
        // given
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");

        Page<Board> page = new PageImpl<>(List.of(board));
        given(boardRepository.findAll(any(PageRequest.class))).willReturn(page);

        // when
        Page<Board> result = boardService.findAll(PageRequest.of(0, 10));

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("제목");
    }

    @Test
    @DisplayName("존재하는 게시글 단건 조회 성공")
    void findById_success() {
        // given
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");

        given(boardRepository.findById(1L)).willReturn(Optional.of(board));

        // when
        Board result = boardService.findById(1L);

        // then
        assertThat(result.getTitle()).isEqualTo("제목");
        assertThat(result.getAuthor()).isEqualTo("작성자");
    }

    @Test
    @DisplayName("존재하지 않는 게시글 조회 시 BoardNotFoundException 발생")
    void findById_notFound() {
        // given
        given(boardRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> boardService.findById(999L))
                .isInstanceOf(BoardNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("게시글 수정 - 변경 감지(Dirty Checking)로 저장")
    void update() {
        // given
        Board board = new Board();
        board.setTitle("원래 제목");
        board.setAuthor("작성자");
        board.setContent("원래 내용");

        given(boardRepository.findById(1L)).willReturn(Optional.of(board));

        Board updateRequest = new Board();
        updateRequest.setTitle("수정된 제목");
        updateRequest.setAuthor("작성자");
        updateRequest.setContent("수정된 내용");

        // when
        boardService.update(1L, updateRequest);

        // then — save() 없이 필드만 바꿨어도 반영됨 (실제 @Transactional 환경에선 dirty checking)
        assertThat(board.getTitle()).isEqualTo("수정된 제목");
        assertThat(board.getContent()).isEqualTo("수정된 내용");
    }

    @Test
    @DisplayName("존재하지 않는 게시글 수정 시 BoardNotFoundException 발생")
    void update_notFound() {
        // given
        given(boardRepository.findById(999L)).willReturn(Optional.empty());

        Board updateRequest = new Board();
        updateRequest.setTitle("수정된 제목");
        updateRequest.setAuthor("작성자");
        updateRequest.setContent("수정된 내용");

        // when & then
        assertThatThrownBy(() -> boardService.update(999L, updateRequest))
                .isInstanceOf(BoardNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("게시글 삭제 성공")
    void delete() {
        // given
        Board board = new Board();
        board.setTitle("제목");
        board.setAuthor("작성자");
        board.setContent("내용");

        given(boardRepository.findById(1L)).willReturn(Optional.of(board));

        // when
        boardService.delete(1L);

        // then
        verify(boardRepository).delete(board);
    }

    @Test
    @DisplayName("존재하지 않는 게시글 삭제 시 BoardNotFoundException 발생")
    void delete_notFound() {
        // given
        given(boardRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> boardService.delete(999L))
                .isInstanceOf(BoardNotFoundException.class)
                .hasMessageContaining("999");
    }
}
