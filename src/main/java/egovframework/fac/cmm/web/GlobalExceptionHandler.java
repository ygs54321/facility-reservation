package egovframework.fac.cmm.web;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import egovframework.fac.cmm.BizException;

/** 컨트롤러에서 따로 처리하지 않은 예외 → 공통 오류 화면 */
@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public String biz(BizException e, Model model) {
        model.addAttribute("errorMessage", e.getMessage());
        return "common/error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadSize(Model model) {
        model.addAttribute("errorMessage", "첨부 파일은 파일당 10MB, 전체 50MB 까지 올릴 수 있습니다.");
        return "common/error";
    }

    @ExceptionHandler(Exception.class)
    public String other(Exception e, HttpServletRequest request, Model model) {
        LOG.error("처리 중 오류 : {}", request.getRequestURI(), e);
        model.addAttribute("errorMessage", "처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
        return "common/error";
    }
}
