package egovframework.fac.board.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.board.service.AttachFileVO;
import egovframework.fac.board.service.BoardSearchVO;
import egovframework.fac.board.service.BoardVO;

@Mapper("boardMapper")
public interface BoardMapper {

    List<BoardVO> selectBoardList(BoardSearchVO search);

    List<BoardVO> selectPinnedList(String boardType);

    int selectBoardCount(BoardSearchVO search);

    BoardVO selectBoard(@Param("boardType") String boardType, @Param("boardId") Long boardId);

    int increaseViewCount(Long boardId);

    int insertBoard(BoardVO board);

    int updateBoard(BoardVO board);

    int deleteBoard(Long boardId);

    List<BoardVO> selectRecentList(@Param("boardType") String boardType, @Param("count") int count);

    /* ===== 첨부파일 ===== */

    List<AttachFileVO> selectFileList(Long boardId);

    AttachFileVO selectFile(Long fileId);

    int insertFile(AttachFileVO file);

    int deleteFile(@Param("boardId") Long boardId, @Param("fileId") Long fileId);
}
