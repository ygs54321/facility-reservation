package egovframework.fac.facility.web;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.fac.cmm.FileStore;
import egovframework.fac.facility.service.FacilitySearchVO;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.service.FacilityVO;

/** 사용자 : 시설 목록 / 상세 / 이미지 */
@Controller
public class FacilityController {

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    @Resource(name = "fileStore")
    private FileStore fileStore;

    @GetMapping("/facility/list.do")
    public String list(@ModelAttribute("searchVO") FacilitySearchVO searchVO, Model model) {
        model.addAttribute("paginationInfo", searchVO.buildPagination(facilityService.selectActiveFacilityCount(searchVO)));
        model.addAttribute("facilityList", facilityService.selectActiveFacilityList(searchVO));
        RegionFilter.addTo(model, searchVO, facilityService);
        return "facility/list";
    }

    @GetMapping("/facility/detail.do")
    public String detail(@RequestParam Long facilityId, Model model) {
        model.addAttribute("facility", facilityService.selectFacility(facilityId));
        return "facility/detail";
    }

    /** 시설 사진 (웹 루트 밖에 저장된 파일을 스트리밍) */
    @GetMapping("/facility/image.do")
    public void image(@RequestParam Long facilityId, HttpServletRequest request, HttpServletResponse response) throws IOException {
        FacilityVO f = facilityService.selectFacility(facilityId);
        File file = fileStore.get(FileStore.DIR_FACILITY, f.getImagePath());
        if (file == null) {
            response.sendRedirect(request.getContextPath() + "/images/no-image.svg");
            return;
        }
        String type = Files.probeContentType(file.toPath());
        response.setContentType(type != null ? type : "image/jpeg");
        response.setHeader("Cache-Control", "max-age=3600");
        response.setContentLengthLong(file.length());
        Files.copy(file.toPath(), response.getOutputStream());
    }
}
