package egovframework.fac.board.service;

import egovframework.fac.cmm.BizException;

/** URL 경로(notice / qna) ↔ DB 코드(NOTICE / QNA) */
public enum BoardType {

    NOTICE("notice", "공지사항", true),
    QNA("qna", "문의게시판", false);

    private final String path;
    private final String title;
    /** 관리자만 글쓰기 */
    private final boolean adminOnlyWrite;

    BoardType(String path, String title, boolean adminOnlyWrite) {
        this.path = path;
        this.title = title;
        this.adminOnlyWrite = adminOnlyWrite;
    }

    public static BoardType fromPath(String path) {
        for (BoardType t : values()) {
            if (t.path.equals(path)) {
                return t;
            }
        }
        throw new BizException("존재하지 않는 게시판입니다.");
    }

    public String getCode() { return name(); }
    public String getPath() { return path; }
    public String getTitle() { return title; }
    public boolean isAdminOnlyWrite() { return adminOnlyWrite; }

    /** 게시글당 첨부 개수 : 공지(설명용 화면 사진 포함)는 10개, 문의는 5개 */
    public int getMaxFiles() {
        return this == NOTICE ? 10 : 5;
    }
}
