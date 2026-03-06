package com.example.board.service;

import com.example.board.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BoardService {

    Page<Board> findAll(Pageable pageable);

    Board findById(Long id);

    Long save(Board board);

    void update(Long id, Board updatedBoard);

    void delete(Long id);
}
