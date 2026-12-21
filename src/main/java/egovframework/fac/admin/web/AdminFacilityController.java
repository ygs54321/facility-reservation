package egovframework.fac.admin.web;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.GwangjuRegion;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.service.FacilityVO;

/** 관리자 : 시설 등록·수정·삭제 */
@Controller
public class AdminFacilityController {

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    /** 등록·수정 화면의 동 선택 목록 (저장 오류로 폼을 다시 보여줄 때도 필요) */
    @ModelAttribute("regionGroups")
    public Map<String, List<String>> regionGroups() {
        return GwangjuRegion.groups();
    }

    @GetMapping("/admin/facility/list.do")
    public String list(Model model) {
        model.addAttribute("facilityList", facilityService.selectFacilityList(false));
        return "admin/facility/list";
    }

    /** facilityId 가 없으면 등록, 있으면 수정 화면 */
    @GetMapping("/admin/facility/form.do")
    public String form(@RequestParam(required = false) Long facilityId, Model model) {
        model.addAttribute("facility", facilityId == null ? new FacilityVO() : facilityService.selectFacility(facilityId));
        return "admin/facility/form";
    }

    @PostMapping("/admin/facility/save.do")
    public String save(@ModelAttribute("facility") FacilityVO facility,
                       @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                       @RequestParam(name = "removeImage", defaultValue = "false") boolean removeImage,
                       Model model, RedirectAttributes ra) {
        try {
            if (facility.getFacilityId() == null) {
                facilityService.insertFacility(facility, imageFile);
                ra.addFlashAttribute("msg", "시설을 등록했습니다.");
            } else {
                facilityService.updateFacility(facility, imageFile, removeImage);
                ra.addFlashAttribute("msg", "시설 정보를 수정했습니다.");
            }
        } catch (BizException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/facility/form";
        }
        return "redirect:/admin/facility/list.do";
    }

    @PostMapping("/admin/facility/delete.do")
    public String delete(@RequestParam Long facilityId, RedirectAttributes ra) {
        boolean deleted = facilityService.deleteFacility(facilityId);
        ra.addFlashAttribute("msg", deleted
                ? "시설을 삭제했습니다."
                : "예약 이력이 있어 삭제 대신 '사용 안 함'으로 변경했습니다. (이력 보존)");
        return "redirect:/admin/facility/list.do";
    }
}
