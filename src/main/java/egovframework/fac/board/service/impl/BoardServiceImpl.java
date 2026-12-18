package egovframework.fac.board.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import egovframework.fac.board.service.AttachFileVO;
import egovframework.fac.board.service.BoardSearchVO;
import egovframework.fac.board.service.BoardService;
import egovframework.fac.board.service.BoardType;
import egovframework.fac.board.service.BoardVO;
import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.FileStore;
import egovframework.fac.cmm.LoginUser;

@Service("boardService")
public class BoardServiceImpl extends EgovAbstractServiceImpl implements BoardService {

    @Resource(name = "boardMapper")
    private BoardMapper boardMapper;

    @Resource(name = "fileStore")
    private FileStore fileStore;

    @Override
    public List<BoardVO> selectBoardList(BoardSearchVO search) {
        return boardMapper.selectBoardList(search);
    }

    @Override
    public List<BoardVO> selectPinnedList(BoardType type) {
        return boardMapper.selectPinnedList(type.getCode());
    }

    @Override
    public int selectBoardCount(BoardSearchVO search) {
        return boardMapper.selectBoardCount(search);
    }

    @Override
    @Transactional
    public BoardVO selectBoard(BoardType type, Long boardId, boolean increaseView) {
        BoardVO board = boardId == null ? null : boardMapper.selectBoard(type.getCode(), boardId);
        if (board == null) {
            throw new BizException("존재하지 않거나 삭제된 게시글입니다.");
        }
        if (increaseView) {
            boardMapper.increaseViewCount(boardId);
            board.setViewCount(board.getViewCount() + 1);
        }
        board.setFiles(boardMapper.selectFileList(boardId));
        return board;
    }

    @Override
    @Transactional
    public Long insertBoard(BoardType type, BoardVO board, List<MultipartFile> files, LoginUser user) {
        if (type.isAdminOnlyWrite() && !user.isAdmin()) {
            throw new BizException(type.getTitle() + "은(는) 관리자만 작성할 수 있습니다.");
        }
        validate(board);
        applyPinned(type, board, user);
        board.setBoardType(type.getCode());
        board.setWriterId(user.getMemberId());
        boardMapper.insertBoard(board);
        saveFiles(board.getBoardId(), files, 0, type.getMaxFiles());
        return board.getBoardId();
    }

    @Override
    @Transactional
    public void updateBoard(BoardType type, BoardVO board, List<MultipartFile> files,
                            List<Long> deleteFileIds, LoginUser user) {
        BoardVO old = selectBoard(type, board.getBoardId(), false);
        if (!canModify(old, user)) {
            throw new BizException("작성자 본인만 수정할 수 있습니다.");
        }
        validate(board);
        applyPinned(type, board, user);
        boardMapper.updateBoard(board);

        int remain = old.getFiles().size();
        if (deleteFileIds != null) {
            for (AttachFileVO f : old.getFiles()) {
                if (deleteFileIds.contains(f.getFileId())) {
                    boardMapper.deleteFile(old.getBoardId(), f.getFileId());
                    deleteAfterCommit(f.getSavedName());
                    remain--;
                }
            }
        }
        saveFiles(old.getBoardId(), files, remain, type.getMaxFiles());
    }

    @Override
    @Transactional
    public void deleteBoard(BoardType type, Long boardId, LoginUser user) {
        BoardVO old = selectBoard(type, boardId, false);
        if (!canModify(old, user)) {
            throw new BizException("작성자 본인만 삭제할 수 있습니다.");
        }
        boardMapper.deleteBoard(boardId); // ATTACH_FILE 은 ON DELETE CASCADE
        for (AttachFileVO f : old.getFiles()) {
            deleteAfterCommit(f.getSavedName());
        }
    }

    @Override
    public AttachFileVO selectFile(Long fileId) {
        AttachFileVO f = fileId == null ? null : boardMapper.selectFile(fileId);
        if (f == null) {
            throw new BizException("파일을 찾을 수 없습니다.");
        }
        return f;
    }

    @Override
    public List<BoardVO> selectRecentList(BoardType type, int count) {
        return boardMapper.selectRecentList(type.getCode(), count);
    }

    @Override
    public boolean canModify(BoardVO board, LoginUser user) {
        return user != null && (user.isAdmin() || user.getMemberId().equals(board.getWriterId()));
    }

    /* ------------------------------------------------------------------ */

    private void saveFiles(Long boardId, List<MultipartFile> files, int existingCount, int maxFiles) {
        List<MultipartFile> valid = new ArrayList<>();
        if (files != null) {
            for (MultipartFile f : files) {
                if (f != null && !f.isEmpty()) {
                    valid.add(f);
                }
            }
        }
        if (!valid.isEmpty() && existingCount + valid.size() > maxFiles) {
            throw new BizException("첨부파일은 게시글당 최대 " + maxFiles + "개까지 올릴 수 있습니다.");
        }
        for (MultipartFile mf : valid) {
            String savedName = fileStore.save(mf, FileStore.DIR_BOARD, null);
            deleteOnRollback(savedName);

            AttachFileVO af = new AttachFileVO();
            af.setBoardId(boardId);
            af.setOriginalName(StringUtils.getFilename(StringUtils.cleanPath(mf.getOriginalFilename())));
            af.setSavedName(savedName);
            af.setFileSize(mf.getSize());
            boardMapper.insertFile(af);
        }
    }

    /** DB 커밋이 끝난 뒤에만 실제 파일 삭제 (롤백되면 파일 유지) */
    private void deleteAfterCommit(String savedName) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                fileStore.delete(FileStore.DIR_BOARD, savedName);
            }
        });
    }

    /** 트랜잭션이 롤백되면 방금 저장한 파일을 지워 고아 파일이 남지 않게 함 */
    private void deleteOnRollback(String savedName) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    fileStore.delete(FileStore.DIR_BOARD, savedName);
                }
            }
        });
    }

    /** 상단 고정은 공지사항 + 관리자만 (파라미터 조작으로 문의글을 고정하지 못하게) */
    private static void applyPinned(BoardType type, BoardVO b, LoginUser user) {
        boolean allowed = type == BoardType.NOTICE && user.isAdmin();
        b.setPinnedYn(allowed && "Y".equals(b.getPinnedYn()) ? "Y" : "N");
    }

    private static void validate(BoardVO b) {
        if (!StringUtils.hasText(b.getTitle()) || b.getTitle().trim().length() > 200) {
            throw new BizException("제목을 200자 이내로 입력해 주세요.");
        }
        if (!StringUtils.hasText(b.getContent())) {
            throw new BizException("내용을 입력해 주세요.");
        }
        b.setTitle(b.getTitle().trim());
    }
}
