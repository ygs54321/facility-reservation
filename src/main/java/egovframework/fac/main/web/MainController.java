package egovframework.fac.main.web;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.fac.board.service.BoardService;
import egovframework.fac.board.service.BoardType;
import egovframework.fac.facility.service.FacilitySearchVO;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.web.RegionFilter;

@Controller
public class MainController {

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    @Resource(name = "boardService")
    private BoardService boardService;

    @GetMapping("/main.do")
    public String main(@RequestParam(required = false) String region, Model model) {
        FacilitySearchVO search = new FacilitySearchVO();
        search.setRegion(region);
        search.setRecordCountPerPage(8); // 메인에는 앞의 8곳만 (카드 4칸 x 2줄)
        model.addAttribute("facilityList", facilityService.selectActiveFacilityList(search));
        RegionFilter.addTo(model, search, facilityService);
        model.addAttribute("noticeList", boardService.selectRecentList(BoardType.NOTICE, 5));
        model.addAttribute("qnaList", boardService.selectRecentList(BoardType.QNA, 5));
        return "main";
    }
}
