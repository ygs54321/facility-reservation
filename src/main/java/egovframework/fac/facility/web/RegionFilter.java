package egovframework.fac.facility.web;

import org.springframework.ui.Model;

import egovframework.fac.cmm.GwangjuRegion;
import egovframework.fac.facility.service.FacilitySearchVO;
import egovframework.fac.facility.service.FacilityService;

/** 메인·시설 목록이 함께 쓰는 동 선택 처리 (화면 : common/regionSelect.jsp) */
public final class RegionFilter {

    private RegionFilter() { }

    /** 드롭다운에 필요한 값(구·동 목록, 동별 시설 수, 선택한 동)을 모델에 담는다 */
    public static void addTo(Model model, FacilitySearchVO search, FacilityService facilityService) {
        model.addAttribute("regionGroups", GwangjuRegion.groups());
        model.addAttribute("regionCounts", facilityService.selectRegionCounts());
        model.addAttribute("region", search.getRegion());
    }
}
