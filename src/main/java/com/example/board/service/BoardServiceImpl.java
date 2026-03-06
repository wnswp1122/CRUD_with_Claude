package com.example.board.service;

import com.example.board.entity.Board;
import com.example.board.exception.BoardNotFoundException;
import com.example.board.repository.BoardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;

    public BoardServiceImpl(BoardRepository boardRepository) {
        this.boardRepository = boardRepository;
    }

    @Override
    public Page<Board> findAll(Pageable pageable) {
        return boardRepository.findAll(pageable);
    }

    @Override
    public Board findById(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new BoardNotFoundException(id));
    }

    @Override
    @Transactional
    public Long save(Board board) {
        return boardRepository.save(board).getId();
    }

    @Override
    @Transactional
    public void update(Long id, Board updatedBoard) {
        Board board = findById(id);
        board.updateFrom(updatedBoard);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Board board = findById(id);
        boardRepository.delete(board);
    }
}
