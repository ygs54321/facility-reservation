package egovframework.fac.cmm;

/** 업무 규칙 위반 (사용자에게 그대로 보여줄 메시지를 담는다) */
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BizException(String message) {
        super(message);
    }
}
