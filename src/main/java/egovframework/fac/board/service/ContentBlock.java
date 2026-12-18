package egovframework.fac.board.service;

import java.io.Serializable;

/** 게시글 본문 조각 : 글자(text) 또는 본문 속 이미지(image) 중 하나 */
public class ContentBlock implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String text;
    private final AttachFileVO image;

    private ContentBlock(String text, AttachFileVO image) {
        this.text = text;
        this.image = image;
    }

    public static ContentBlock text(String text) { return new ContentBlock(text, null); }
    public static ContentBlock image(AttachFileVO image) { return new ContentBlock(null, image); }

    public String getText() { return text; }
    public AttachFileVO getImage() { return image; }
    public boolean isImageBlock() { return image != null; }
}
