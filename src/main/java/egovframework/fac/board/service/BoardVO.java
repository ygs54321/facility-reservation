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
}
