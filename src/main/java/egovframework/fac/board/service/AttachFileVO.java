package egovframework.fac.board.service;

import java.io.Serializable;

public class AttachFileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long fileId;
    private Long boardId;
    private String originalName;
    private String savedName;
    private Long fileSize;
    /** 본문에 {{img:N}} 으로 끼워 넣은 이미지인지 (첨부 목록에서는 숨김) */
    private boolean inline;

    public boolean isImage() {
        String n = originalName == null ? "" : originalName.toLowerCase(java.util.Locale.ROOT);
        int dot = n.lastIndexOf('.');
        return dot >= 0 && egovframework.fac.cmm.FileStore.IMAGE_EXT.contains(n.substring(dot + 1));
    }

    public boolean isInline() { return inline; }
    public void setInline(boolean inline) { this.inline = inline; }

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
