package egovframework.fac.board.service;

import java.io.Serializable;

public class AttachFileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long fileId;
    private Long boardId;
    private String originalName;
    private String savedName;
    private Long fileSize;

    /** 화면 표시용 (예: 1.2 MB) */
    public String getFileSizeText() {
        if (fileSize == null) {
            return "";
        }
        if (fileSize < 1024) {
            return fileSize + " B";
        }
        if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        }
        return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }

    public Long getFileId() { return fileId; }
    public void setFileId(Long fileId) { this.fileId = fileId; }
    public Long getBoardId() { return boardId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getSavedName() { return savedName; }
    public void setSavedName(String savedName) { this.savedName = savedName; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
}
