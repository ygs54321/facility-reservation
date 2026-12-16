package egovframework.fac.main.web;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import egovframework.fac.board.service.BoardService;
import egovframework.fac.board.service.BoardType;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.service.FacilityVO;

@Controller
public class MainController {

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    @Resource(name = "boardService")
    private BoardService boardService;

    @GetMapping("/main.do")
    public String main(Model model) {
        List<FacilityVO> facilities = facilityService.selectFacilityList(true);
        model.addAttribute("facilityList", facilities.size() > 6 ? facilities.subList(0, 6) : facilities);
        model.addAttribute("noticeList", boardService.selectRecentList(BoardType.NOTICE, 5));
        model.addAttribute("qnaList", boardService.selectRecentList(BoardType.QNA, 5));
        return "main";
    }
}
