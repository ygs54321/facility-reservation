package egovframework.fac.board.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import egovframework.fac.cmm.LoginUser;

public interface BoardService {

    List<BoardVO> selectBoardList(BoardSearchVO search);

    /** 상단 고정 글 (주요 공지) */
    List<BoardVO> selectPinnedList(BoardType type);

    int selectBoardCount(BoardSearchVO search);

    /** 상세 (첨부파일 포함). increaseView 가 true 면 조회수 +1 */
    BoardVO selectBoard(BoardType type, Long boardId, boolean increaseView);

    Long insertBoard(BoardType type, BoardVO board, List<MultipartFile> files, LoginUser user);

    void updateBoard(BoardType type, BoardVO board, List<MultipartFile> files, List<Long> deleteFileIds, LoginUser user);

    void deleteBoard(BoardType type, Long boardId, LoginUser user);

    AttachFileVO selectFile(Long fileId);

    /** 최근 글 (메인 화면) */
    List<BoardVO> selectRecentList(BoardType type, int count);

    /** 수정·삭제 권한 : 작성자 본인 또는 관리자 */
    boolean canModify(BoardVO board, LoginUser user);
}
