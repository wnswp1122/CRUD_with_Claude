package com.example.board.service;

import com.example.board.entity.Board;
import com.example.board.exception.BoardNotFoundException;
import com.example.board.repository.BoardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)  // 기본적으로 읽기 전용 → 성능 최적화 (dirty checking 생략)
public class BoardService {

    private final BoardRepository boardRepository;

    public BoardService(BoardRepository boardRepository) {
        this.boardRepository = boardRepository;
    }

    // 목록 조회 (페이지네이션)
    public Page<Board> findAll(Pageable pageable) {
        return boardRepository.findAll(pageable);
    }

    // 단건 조회
    public Board findById(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new BoardNotFoundException(id));
    }

    // 등록
    @Transactional
    public Long save(Board board) {
        return boardRepository.save(board).getId();
    }

    // 수정 — 변경 감지(Dirty Checking)로 save() 호출 없이 자동 UPDATE
    @Transactional
    public void update(Long id, Board updatedBoard) {
        Board board = findById(id);
        board.setTitle(updatedBoard.getTitle());
        board.setAuthor(updatedBoard.getAuthor());
        board.setContent(updatedBoard.getContent());
    }

    // 삭제
    @Transactional
    public void delete(Long id) {
        Board board = findById(id);  // 존재하지 않으면 BoardNotFoundException
        boardRepository.delete(board);
    }
}
