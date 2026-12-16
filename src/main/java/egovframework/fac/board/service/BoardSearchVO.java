package egovframework.fac.board.service;

import egovframework.fac.cmm.SearchVO;

public class BoardSearchVO extends SearchVO {

    private static final long serialVersionUID = 1L;

    /** NOTICE / QNA (URL 경로에서 세팅) */
    private String boardType;

    public String getBoardType() { return boardType; }
    public void setBoardType(String boardType) { this.boardType = boardType; }
}
