package egovframework.fac.board.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class BoardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long boardId;
    private String boardType;
    private String title;
    private String content;
    private Long writerId;
    private Integer viewCount;
    /** 상단 고정(주요 공지) Y/N */
    private String pinnedYn = "N";
    private String createdAt;

    /* 조회용 */
    private String writerName;
    private int fileCount;
    private List<AttachFileVO> files = new ArrayList<>();

    public Long getBoardId() { return boardId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }
    public String getBoardType() { return boardType; }
    public void setBoardType(String boardType) { this.boardType = boardType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getWriterId() { return writerId; }
    public void setWriterId(Long writerId) { this.writerId = writerId; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getWriterName() { return writerName; }
    public void setWriterName(String writerName) { this.writerName = writerName; }
    public int getFileCount() { return fileCount; }
    public void setFileCount(int fileCount) { this.fileCount = fileCount; }
    public List<AttachFileVO> getFiles() { return files; }
    public void setFiles(List<AttachFileVO> files) { this.files = files; }

    public String getPinnedYn() { return pinnedYn; }
    public void setPinnedYn(String pinnedYn) { this.pinnedYn = pinnedYn; }
    public boolean isPinned() { return "Y".equals(pinnedYn); }

    private static final java.util.regex.Pattern IMG_TOKEN = java.util.regex.Pattern.compile("\\{\\{img:(\\d{1,2})\\}\\}");

    /**
     * 본문을 글자/이미지 조각으로 나눈다.
     *  - {{img:N}} : 이 글의 N번째 첨부파일이 이미지면 그 자리에 표시 (다른 글의 파일은 참조 불가)
     *  - 글자는 JSP 에서 c:out 으로 이스케이프되므로 HTML 을 넣을 수 없다 (XSS 방지)
     *  - 본문에 쓰인 이미지는 첨부 목록에서 숨긴다
     */
    public List<ContentBlock> getContentBlocks() {
        List<ContentBlock> blocks = new ArrayList<>();
        if (content == null) {
            return blocks;
        }
        java.util.regex.Matcher m = IMG_TOKEN.matcher(content);
        int last = 0;
        while (m.find()) {
            int n = Integer.parseInt(m.group(1));
            AttachFileVO f = n >= 1 && n <= files.size() ? files.get(n - 1) : null;
            if (f == null || !f.isImage()) {
                continue; // 잘못된 번호는 글자 그대로 둔다
            }
            if (m.start() > last) {
                blocks.add(ContentBlock.text(content.substring(last, m.start())));
            }
            blocks.add(ContentBlock.image(f));
            f.setInline(true);
            last = m.end();
        }
        if (last < content.length()) {
            blocks.add(ContentBlock.text(content.substring(last)));
        }
        return blocks;
    }
}
