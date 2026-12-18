package egovframework.fac.board.web;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.board.service.AttachFileVO;
import egovframework.fac.board.service.BoardSearchVO;
import egovframework.fac.board.service.BoardService;
import egovframework.fac.board.service.BoardType;
import egovframework.fac.board.service.BoardVO;
import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.FileStore;
import egovframework.fac.cmm.LoginUser;

/**
 * 공지사항(/board/notice/...) · 문의게시판(/board/qna/...) 공용 컨트롤러
 * 글쓰기·수정·삭제는 LoginInterceptor 적용 (dispatcher-servlet.xml)
 */
@Controller
public class BoardController {

    private static final String VIEWED_KEY = "viewedBoards";

    @Resource(name = "boardService")
    private BoardService boardService;

    @Resource(name = "fileStore")
    private FileStore fileStore;

    @ModelAttribute("boardType")
    public BoardType boardType(@PathVariable(name = "type", required = false) String type) {
        return type == null ? null : BoardType.fromPath(type);
    }

    @GetMapping("/board/{type}/list.do")
    public String list(@ModelAttribute("boardType") BoardType type,
                       @ModelAttribute("searchVO") BoardSearchVO searchVO, Model model) {
        searchVO.setBoardType(type.getCode());
        // 검색하지 않을 때 : 고정 글은 모든 페이지 맨 위에 따로 보여주고, 일반 목록에서는 뺀다
        boolean searching = StringUtils.hasText(searchVO.getSearchKeyword());
        searchVO.setExcludePinned(!searching);
        model.addAttribute("pinnedList", searching ? Collections.emptyList() : boardService.selectPinnedList(type));
        PaginationInfo paginationInfo = searchVO.buildPagination(boardService.selectBoardCount(searchVO));
        model.addAttribute("boardList", boardService.selectBoardList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        return "board/list";
    }

    @GetMapping("/board/{type}/view.do")
    @SuppressWarnings("unchecked")
    public String view(@ModelAttribute("boardType") BoardType type, @RequestParam Long boardId,
                       @ModelAttribute("searchVO") BoardSearchVO searchVO,
                       HttpSession session, Model model) {
        // 같은 세션에서 새로고침할 때마다 조회수가 오르지 않도록
        Set<Long> viewed = (Set<Long>) session.getAttribute(VIEWED_KEY);
        if (viewed == null) {
            viewed = new HashSet<>();
            session.setAttribute(VIEWED_KEY, viewed);
        }
        BoardVO board = boardService.selectBoard(type, boardId, viewed.add(boardId));
        LoginUser user = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);

        model.addAttribute("board", board);
        model.addAttribute("canModify", boardService.canModify(board, user));
        return "board/view";
    }

    @GetMapping("/board/{type}/writeForm.do")
    public String writeForm(@ModelAttribute("boardType") BoardType type,
                            @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        if (type.isAdminOnlyWrite() && !user.isAdmin()) {
            throw new BizException(type.getTitle() + "은(는) 관리자만 작성할 수 있습니다.");
        }
        model.addAttribute("board", new BoardVO());
        return "board/form";
    }

    @PostMapping("/board/{type}/write.do")
    public String write(@ModelAttribute("boardType") BoardType type, @ModelAttribute("board") BoardVO board,
                        @RequestParam(name = "uploadFiles", required = false) List<MultipartFile> files,
                        @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user,
                        Model model, RedirectAttributes ra) {
        Long boardId;
        try {
            boardId = boardService.insertBoard(type, board, files, user);
        } catch (BizException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "board/form";
        }
        ra.addFlashAttribute("msg", "등록되었습니다.");
        ra.addAttribute("boardId", boardId);
        return "redirect:/board/" + type.getPath() + "/view.do";
    }

    @GetMapping("/board/{type}/editForm.do")
    public String editForm(@ModelAttribute("boardType") BoardType type, @RequestParam Long boardId,
                           @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, Model model) {
        BoardVO board = boardService.selectBoard(type, boardId, false);
        if (!boardService.canModify(board, user)) {
            throw new BizException("작성자 본인만 수정할 수 있습니다.");
        }
        model.addAttribute("board", board);
        return "board/form";
    }

    @PostMapping("/board/{type}/update.do")
    public String update(@ModelAttribute("boardType") BoardType type, @ModelAttribute("board") BoardVO board,
                         @RequestParam(name = "uploadFiles", required = false) List<MultipartFile> files,
                         @RequestParam(name = "deleteFileIds", required = false) List<Long> deleteFileIds,
                         @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, RedirectAttributes ra) {
        try {
            boardService.updateBoard(type, board, files, deleteFileIds, user);
            ra.addFlashAttribute("msg", "수정되었습니다.");
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            ra.addAttribute("boardId", board.getBoardId());
            return "redirect:/board/" + type.getPath() + "/editForm.do";
        }
        ra.addAttribute("boardId", board.getBoardId());
        return "redirect:/board/" + type.getPath() + "/view.do";
    }

    @PostMapping("/board/{type}/delete.do")
    public String delete(@ModelAttribute("boardType") BoardType type, @RequestParam Long boardId,
                         @SessionAttribute(LoginUser.SESSION_KEY) LoginUser user, RedirectAttributes ra) {
        boardService.deleteBoard(type, boardId, user);
        ra.addFlashAttribute("msg", "삭제되었습니다.");
        return "redirect:/board/" + type.getPath() + "/list.do";
    }

    /** 본문 속 이미지 : 이미지 확장자만, 형식은 확장자로 고정 + nosniff */
    @GetMapping("/board/file/image.do")
    public void image(@RequestParam Long fileId, HttpServletResponse response) throws IOException {
        AttachFileVO af = boardService.selectFile(fileId);
        File file = af.isImage() ? fileStore.get(FileStore.DIR_BOARD, af.getSavedName()) : null;
        if (file == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String name = af.getOriginalName().toLowerCase(java.util.Locale.ROOT);
        String type = name.endsWith(".png") ? "image/png" : name.endsWith(".gif") ? "image/gif"
                : name.endsWith(".webp") ? "image/webp" : "image/jpeg";
        response.setContentType(type);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "max-age=3600");
        response.setContentLengthLong(file.length());
        Files.copy(file.toPath(), response.getOutputStream());
    }

    /** 첨부파일 다운로드 : 한글 파일명은 RFC 5987(filename*=UTF-8'') 로 인코딩 */
    @GetMapping("/board/file/download.do")
    public void download(@RequestParam Long fileId, HttpServletResponse response) throws IOException {
        AttachFileVO af = boardService.selectFile(fileId);
        File file = fileStore.get(FileStore.DIR_BOARD, af.getSavedName());
        if (file == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "파일이 서버에 없습니다.");
            return;
        }
        response.setContentType("application/octet-stream");
        response.setContentLengthLong(file.length());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(af.getOriginalName(), StandardCharsets.UTF_8).build().toString());
        Files.copy(file.toPath(), response.getOutputStream());
    }
}
