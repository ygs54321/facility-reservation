package egovframework.fac.board.service;

import egovframework.fac.cmm.SearchVO;

public class BoardSearchVO extends SearchVO {

    private static final long serialVersionUID = 1L;

    /** NOTICE / QNA (URL 경로에서 세팅) */
    private String boardType;

    /** 상단 고정 글을 일반 목록에서 뺄지 (검색하지 않을 때만) */
    private boolean excludePinned;

    public boolean isExcludePinned() { return excludePinned; }
    public void setExcludePinned(boolean excludePinned) { this.excludePinned = excludePinned; }
    public String getBoardType() { return boardType; }
    public void setBoardType(String boardType) { this.boardType = boardType; }
}
